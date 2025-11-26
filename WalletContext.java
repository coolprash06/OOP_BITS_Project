public class WalletContext
{
    // Shared wallet for the demo student
    private static Wallet studentWallet = new Wallet("STUDENT_DEMO");

    public static Wallet getStudentWallet() {
        return studentWallet;
    }
}
