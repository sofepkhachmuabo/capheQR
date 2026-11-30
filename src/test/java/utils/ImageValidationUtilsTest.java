package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ImageValidationUtilsTest {

    @Test
    void acceptsValidPngAndJpgFilenamesUrlsAndBase64() {
        assertNull(ImageValidationUtils.validateImageReference(null));
        assertNull(ImageValidationUtils.validateImageReference("   "));
        assertNull(ImageValidationUtils.validateImageReference("ca-phe-sua.jpg"));
        assertNull(ImageValidationUtils.validateImageReference("logo.png"));
        assertNull(ImageValidationUtils.validateImageReference("Drink-Banner.JPEG"));
        assertNull(ImageValidationUtils.validateImageReference("/images/tra-dao.jpg?v=2"));
        assertNull(ImageValidationUtils.validateImageReference("https://cdn.example.com/menu/latte.png?w=600"));
        assertNull(ImageValidationUtils.validateImageReference("https://cdn.example.com/menu/cafe.JPG#preview"));
        assertNull(ImageValidationUtils.validateImageReference("data:image/png;base64,iVBORw0KGgo="));
        assertNull(ImageValidationUtils.validateImageReference("data:image/jpeg;base64,/9j/4AAQSkZJRg=="));
        assertNull(ImageValidationUtils.validateImageReference("DATA:IMAGE/PNG;base64,iVBORw0KGgo="));
    }

    @Test
    void rejectsUnsupportedExtensionsUrlsAndMimeTypes() {
        assertNotNull(ImageValidationUtils.validateImageReference("animated.gif"));
        assertNotNull(ImageValidationUtils.validateImageReference("photo.webp"));
        assertNotNull(ImageValidationUtils.validateImageReference("vector.svg"));
        assertNotNull(ImageValidationUtils.validateImageReference("bitmap.bmp"));
        assertNotNull(ImageValidationUtils.validateImageReference("noextension"));
        assertNotNull(ImageValidationUtils.validateImageReference("https://images.unsplash.com/photo-1541167760496?w=500"));
        assertNotNull(ImageValidationUtils.validateImageReference("https://cdn.example.com/avatar.webp"));
        assertNotNull(ImageValidationUtils.validateImageReference("data:image/svg+xml;base64,PHN2Zz4="));
        assertNotNull(ImageValidationUtils.validateImageReference("data:image/gif;base64,R0lGODlhAQABAIAA"));
        assertNotNull(ImageValidationUtils.validateImageReference("data:image/webp;base64,UklGRh4AAABXRUJQ"));
        assertNotNull(ImageValidationUtils.validateImageReference("data:image/png;base64,"));
        assertNotNull(ImageValidationUtils.validateImageReference("data:image/png;base64,not*valid*base64!"));
    }

    @Test
    void rejectsPathTraversalXssAndOversizedBase64() {
        assertNotNull(ImageValidationUtils.validateImageReference("../secret.png"));
        assertNotNull(ImageValidationUtils.validateImageReference("..\\secret.jpg"));
        assertNotNull(ImageValidationUtils.validateImageReference("javascript:alert(1).png"));
        assertNotNull(ImageValidationUtils.validateImageReference("cafe<script>.jpg"));
        assertNotNull(ImageValidationUtils.validateImageReference("cafe\"onerror=1.png"));
        assertNotNull(ImageValidationUtils.validateImageReference("my drink.png"));

        // Vượt quá 5MB nhị phân (~7.2M ký tự Base64)
        String oversized = "data:image/png;base64," + "A".repeat(7_200_005);
        assertNotNull(ImageValidationUtils.validateImageReference(oversized));
    }
}
