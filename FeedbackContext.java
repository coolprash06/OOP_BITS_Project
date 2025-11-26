public class FeedbackContext
{
    private static FeedbackManager feedbackManager = new FeedbackManager();
    private static int feedbackCounter = 1;

    public static FeedbackManager getFeedbackManager() {
        return feedbackManager;
    }

    public static String generateFeedbackId() {
        return "FB-" + (feedbackCounter++);
    }
}
