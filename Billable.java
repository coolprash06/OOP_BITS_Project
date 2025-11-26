public interface Billable
{
    /**
     * Calculate the bill amount (before payment).
     */
    double calculateBillAmount();

    /**
     * Returns a short description that can be printed
     * on a bill/receipt (month, plan name, event name, etc.).
     */
    String getBillDescription();
}
