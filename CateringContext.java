public class CateringContext
{
    private static int requestCounter = 1;

    public static String generateRequestId() {
        return "CAT-" + (requestCounter++);
    }
}
