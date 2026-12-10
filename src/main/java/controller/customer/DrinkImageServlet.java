package controller.customer;

import dao.DrinkDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.MenuCache;
import utils.MenuCache.CachedImage;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

/**
 * Servlet phục vụ ảnh đồ uống (tách Base64 ra khỏi HTML SSR của /menu và /menu-online).
 * Hỗ trợ bộ đệm LRU, ETag / 304 Not Modified, whitelist MIME chống SVG XSS và header nosniff.
 */
@WebServlet("/drink-image")
public class DrinkImageServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_IMAGE_PATH = "/images/ca-phe-sua.jpg";

    private transient DrinkDao drinkDao;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
    }

    private DrinkDao getDrinkDao() {
        if (drinkDao == null) {
            drinkDao = new DrinkDao();
        }
        return drinkDao;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int drinkId = parsePositiveId(request.getParameter("id"));
        if (drinkId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid drink id.");
            return;
        }

        String vParam = request.getParameter("v");
        String cacheControl = (vParam != null && !vParam.isBlank())
                ? "public, max-age=86400"
                : "public, max-age=300";

        CachedImage cached = MenuCache.getImage(drinkId);
        if (cached != null) {
            serveBinary(request, response, cached.getData(), cached.getContentType(), cached.getETag(), cacheControl);
            return;
        }

        String raw = getDrinkDao().findImageById(drinkId);
        String contextPath = MenuCache.normalizeContextPath(request.getContextPath());
        String fallbackUrl = contextPath + DEFAULT_IMAGE_PATH;

        if (raw == null || raw.isBlank()) {
            response.sendRedirect(fallbackUrl);
            return;
        }

        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);

        if (lower.startsWith("data:image/")) {
            int base64Idx = lower.indexOf(";base64,");
            if (base64Idx < 0) {
                response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Unsupported image media type.");
                return;
            }
            String rawMime = lower.substring("data:".length(), base64Idx).trim();
            String safeMime = whitelistMime(rawMime);
            if (safeMime == null) {
                response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Unsupported image media type.");
                return;
            }

            String base64Body = trimmed.substring(base64Idx + ";base64,".length()).trim();
            if (base64Body.isEmpty()) {
                response.sendRedirect(fallbackUrl);
                return;
            }

            byte[] decoded;
            try {
                decoded = Base64.getMimeDecoder().decode(base64Body);
            } catch (IllegalArgumentException ex) {
                response.sendRedirect(fallbackUrl);
                return;
            }

            if (decoded.length == 0) {
                response.sendRedirect(fallbackUrl);
                return;
            }

            String eTag = computeShortETag(decoded);
            MenuCache.putImage(drinkId, decoded, safeMime, eTag);
            serveBinary(request, response, decoded, safeMime, eTag, cacheControl);
            return;
        }

        if (lower.startsWith("data:")) {
            response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Unsupported media type.");
            return;
        }

        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            if (containsControlChars(trimmed)) {
                response.sendRedirect(fallbackUrl);
                return;
            }
            response.sendRedirect(trimmed);
            return;
        }

        if (containsControlChars(trimmed)
                || trimmed.contains("..")
                || trimmed.indexOf('\\') >= 0
                || lower.startsWith("javascript:")
                || lower.startsWith("vbscript:")) {
            response.sendRedirect(fallbackUrl);
            return;
        }

        String targetUrl;
        if (trimmed.startsWith("/")) {
            targetUrl = (!contextPath.isEmpty() && !trimmed.startsWith(contextPath + "/"))
                    ? contextPath + trimmed
                    : trimmed;
        } else if (lower.startsWith("images/")) {
            targetUrl = contextPath + "/" + trimmed;
        } else {
            targetUrl = contextPath + "/images/" + trimmed;
        }
        response.sendRedirect(targetUrl);
    }

    private static void serveBinary(HttpServletRequest request, HttpServletResponse response,
                                    byte[] data, String contentType, String eTag, String cacheControl)
            throws IOException {
        String ifNoneMatch = request.getHeader("If-None-Match");
        if (matchesETag(ifNoneMatch, eTag)) {
            response.setHeader("ETag", eTag);
            response.setHeader("Cache-Control", cacheControl);
            response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(contentType);
        response.setContentLength(data.length);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("ETag", eTag);
        response.setHeader("Cache-Control", cacheControl);
        ServletOutputStream out = response.getOutputStream();
        out.write(data);
        out.flush();
    }

    private static int parsePositiveId(String raw) {
        if (raw == null || raw.isBlank()) {
            return -1;
        }
        try {
            int parsed = Integer.parseInt(raw.trim());
            return parsed > 0 ? parsed : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static String whitelistMime(String rawMime) {
        switch (rawMime) {
            case "image/jpeg":
            case "image/jpg":
                return "image/jpeg";
            case "image/png":
                return "image/png";
            case "image/webp":
                return "image/webp";
            case "image/gif":
                return "image/gif";
            default:
                return null;
        }
    }

    private static String computeShortETag(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            return "\"" + HexFormat.of().formatHex(digest, 0, 8) + "\"";
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static boolean matchesETag(String ifNoneMatch, String currentETag) {
        if (ifNoneMatch == null || ifNoneMatch.isBlank() || currentETag == null) {
            return false;
        }
        String trimmed = ifNoneMatch.trim();
        if ("*".equals(trimmed)) {
            return true;
        }
        String[] candidates = trimmed.split(",");
        for (String candidate : candidates) {
            String token = candidate.trim();
            if (token.startsWith("W/")) {
                token = token.substring(2).trim();
            }
            if (currentETag.equals(token)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsControlChars(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isISOControl(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
