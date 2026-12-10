package utils;

import org.junit.jupiter.api.Test;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JpaUtilsFallbackTest {

    @Test
    void buildSupabaseIpv6FallbackBuildsDirectUrlAndUserFromPoolerConfig() {
        String poolerUrl = "jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0";
        String poolerUser = "postgres.abc123xyz";

        Map<String, Object> fallback = JpaUtils.buildSupabaseIpv6Fallback(poolerUrl, poolerUser);

        assertEquals(2, fallback.size());
        assertEquals("jdbc:postgresql://db.abc123xyz.supabase.co:5432/postgres?sslmode=require",
                fallback.get("jakarta.persistence.jdbc.url"));
        assertEquals("postgres", fallback.get("jakarta.persistence.jdbc.user"));
    }

    @Test
    void buildSupabaseIpv6FallbackReturnsEmptyForNonPoolerOrInvalidUser() {
        // H2 in-memory URL
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(
                "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa").isEmpty());

        // Local PostgreSQL URL
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(
                "jdbc:postgresql://localhost:5432/postgres", "postgres.abc123xyz").isEmpty());

        // Pooler URL but user not in postgres.<ref> format
        String poolerUrl = "jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require";
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(poolerUrl, "postgres").isEmpty());
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(poolerUrl, "admin.abc123xyz").isEmpty());
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(poolerUrl, "postgres.INVALID_REF!").isEmpty());
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(poolerUrl, "postgres.").isEmpty());
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(null, "postgres.abc123xyz").isEmpty());
        assertTrue(JpaUtils.buildSupabaseIpv6Fallback(poolerUrl, null).isEmpty());
    }

    @Test
    void isNetworkFailureDetectsNestedSocketAndUnknownHostExceptions() {
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("outer", new UnknownHostException("pooler.example.invalid"))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("outer", new IllegalStateException("mid", new SocketException("Network unreachable")))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("outer", new ConnectException("Connection refused"))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("outer", new NoRouteToHostException("No route to host"))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("outer", new SocketTimeoutException("Read timed out"))));

        assertFalse(JpaUtils.isNetworkFailure(null));
        assertFalse(JpaUtils.isNetworkFailure(new IllegalArgumentException("bad argument")));
        assertFalse(JpaUtils.isNetworkFailure(new RuntimeException("sql failure", new SQLException("syntax error"))));
    }

    @Test
    void readPersistenceUrlAndUserReadsTestPersistenceUnitSafely() {
        String[] urlAndUser = JpaUtils.readPersistenceUrlAndUser("CoffeeShopTestPU");
        assertNotNull(urlAndUser);
        assertEquals(2, urlAndUser.length);
        assertNotNull(urlAndUser[0]);
        assertTrue(urlAndUser[0].startsWith("jdbc:h2:"));
        assertEquals("sa", urlAndUser[1]);

        String[] missing = JpaUtils.readPersistenceUrlAndUser("NonExistentPU");
        assertNull(missing[0]);
        assertNull(missing[1]);
    }

    @Test
    void isNetworkFailureDetectsSqlTransientConnectionAndClosedConnectionErrors() {
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("pool timeout",
                        new SQLTransientConnectionException("HikariPool-1 - Connection is not available, request timed out"))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("closed", new SQLException("This connection has been closed."))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("reset", new SQLException("Connection reset"))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("timeout", new SQLException("Connect timed out"))));
        assertTrue(JpaUtils.isNetworkFailure(
                new RuntimeException("backend io",
                        new SQLException("An I/O error occurred while sending to the backend."))));

        assertFalse(JpaUtils.isNetworkFailure(
                new RuntimeException("sql syntax", new SQLException("syntax error at or near SELECT"))));
    }

    @Test
    void resetFactoryOnNetworkFailureIgnoresNonNetworkAndEnforcesCooldown() {
        assertFalse(JpaUtils.resetFactoryOnNetworkFailure(new IllegalArgumentException("bad input")));
        assertFalse(JpaUtils.resetFactoryOnNetworkFailure(new SQLException("duplicate key value")));

        assertTrue(JpaUtils.resetFactoryOnNetworkFailure(
                new SQLTransientConnectionException("HikariPool-1 - request timed out")));
        // Lần gọi ngay sau đó phải bị chặn bởi cooldown 30s
        assertFalse(JpaUtils.resetFactoryOnNetworkFailure(
                new SQLTransientConnectionException("HikariPool-1 - request timed out again")));
    }
}
