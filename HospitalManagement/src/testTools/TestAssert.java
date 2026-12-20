package TestTools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Lightweight assertion and isolation helper for test suites (no JUnit required).
 */
public final class TestAssert {

    private static int suitePassed = 0;
    private static int suiteFailed = 0;
    private static int totalPassed = 0;
    private static int totalFailed = 0;
    private static String currentSuite = "";

    private static final Path PATIENTS_DIR = Path.of("Patients");
    private static final Path PATIENTS_CSV = PATIENTS_DIR.resolve("PatientsData.csv");

    private TestAssert() {
    }

    public static void beginSuite(String name) {
        currentSuite = name;
        suitePassed = 0;
        suiteFailed = 0;
        System.out.println("\n=========================================");
        System.out.println("  SUITE: " + name);
        System.out.println("=========================================");
    }

    public static int[] endSuite() {
        System.out.println("-----------------------------------------");
        System.out.printf("  %s -> Passed: %d, Failed: %d%n", currentSuite, suitePassed, suiteFailed);
        totalPassed += suitePassed;
        totalFailed += suiteFailed;
        return new int[]{suitePassed, suiteFailed};
    }

    public static int getTotalPassed() {
        return totalPassed;
    }

    public static int getTotalFailed() {
        return totalFailed;
    }

    public static void resetTotals() {
        totalPassed = 0;
        totalFailed = 0;
    }

    public static void runTest(String testName, Runnable test) {
        try {
            test.run();
            suitePassed++;
            System.out.println("  [PASS] " + testName);
        } catch (Throwable t) {
            suiteFailed++;
            System.out.println("  [FAIL] " + testName + " -> " + t.getMessage());
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertNull(Object actual, String message) {
        if (actual != null) {
            throw new AssertionError(message + " (expected null, got: " + actual + ")");
        }
    }

    public static void assertNotNull(Object actual, String message) {
        if (actual == null) {
            throw new AssertionError(message + " (expected non-null)");
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected: <" + expected + ">, actual: <" + actual + ">)");
        }
    }

    public static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    public static void assertEquals(double expected, double actual, double delta, String message) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    /** Captures Patients/PatientsData.csv if it exists so tests don't overwrite real data. */
    public static byte[] backupPatientsCsv() {
        try {
            if (Files.exists(PATIENTS_CSV)) {
                return Files.readAllBytes(PATIENTS_CSV);
            }
        } catch (IOException ex) {
            System.err.println("Warning: could not back up PatientsData.csv: " + ex.getMessage());
        }
        return null;
    }

    /** Restores Patients/PatientsData.csv to its state before the test suite ran. */
    public static void restorePatientsCsv(byte[] backup) {
        try {
            if (backup == null) {
                Files.deleteIfExists(PATIENTS_CSV);
            } else {
                Files.createDirectories(PATIENTS_DIR);
                Files.write(PATIENTS_CSV, backup);
            }
        } catch (IOException ex) {
            System.err.println("Warning: could not restore PatientsData.csv: " + ex.getMessage());
        }
    }

    /** Removes temporary patient directories created by tests. */
    public static void deletePatientDirs(List<String> patientIds) {
        for (String id : patientIds) {
            Path dir = PATIENTS_DIR.resolve(id);
            if (!Files.exists(dir)) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
            } catch (IOException ignored) {
            }
        }
    }
}
