public interface Payable
{
    /**
     * Returns the total amount that must be paid
     * for this entity (order, mess bill, event bill, etc.).
     */
    double getAmountToPay();

    /**
     * Returns an ID of the person or club that is paying.
     * For example: studentId, clubId, etc.
     */
    String getPayerId();
}
