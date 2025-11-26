public abstract class PaymentMethod
{
    /**
     * Perform payment for any Payable entity.
     */
    public abstract void pay(Payable payable)
            throws InvalidAmountException, InsufficientBalanceException;
}
