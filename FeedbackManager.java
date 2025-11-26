import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FeedbackManager
{
    private List<Feedback> feedbackList;

    public FeedbackManager() {
        feedbackList = new ArrayList<Feedback>();
    }

    public void addFeedback(Feedback feedback) {
        if (feedback == null) {
            throw new IllegalArgumentException("Feedback cannot be null.");
        }
        feedbackList.add(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return new ArrayList<Feedback>(feedbackList);
    }

    public List<Feedback> getFeedbackByCategory(FeedbackCategory category) {
        List<Feedback> result = new ArrayList<Feedback>();
        for (Feedback f : feedbackList) {
            if (f.getCategory() == category) {
                result.add(f);
            }
        }
        return result;
    }

    public List<Feedback> getFeedbackWithMinRating(int minRating) {
        List<Feedback> result = new ArrayList<Feedback>();
        for (Feedback f : feedbackList) {
            if (f.getRating() >= minRating) {
                result.add(f);
            }
        }
        return result;
    }

    /**
     * Saves all feedback entries to a text file.
     * Each feedback is one line using Feedback.toFileString().
     */
    public void saveToFile(String fileName) throws IOException {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(fileName, true)); // append
            for (Feedback f : feedbackList) {
                writer.write(f.toFileString());
                writer.newLine();
            }
        }
        finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    /**
     * Exports a simple report (for Admin) with only low-rated feedback.
     */
    public void exportLowRatingReport(String fileName, int threshold)
            throws IOException {

        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(fileName));
            writer.write("Low Rating Feedback (rating <= " + threshold + ")");
            writer.newLine();
            writer.write("--------------------------------------------------");
            writer.newLine();

            for (Feedback f : feedbackList) {
                if (f.getRating() <= threshold) {
                    writer.write(f.toString());
                    writer.newLine();
                }
            }
        }
        finally {
            if (writer != null) {
                writer.close();
            }
        }
    }
}
