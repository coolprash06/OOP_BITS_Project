public class DayScholar extends Student
{
    public DayScholar(String userId, String name, String email) {
        super(userId, name, email, "DayScholar");
    }

    @Override
    public String getUserType() {
        return "Day Scholar Student";
    }
}
