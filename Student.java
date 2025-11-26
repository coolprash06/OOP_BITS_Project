public class Student extends User
{
    protected String hostelStatus; // "Hosteller" or "DayScholar"

    public Student(String userId, String name, String email, String hostelStatus) {
        super(userId, name, email);
        this.hostelStatus = hostelStatus;
    }

    public String getHostelStatus() {
        return hostelStatus;
    }

    public void setHostelStatus(String hostelStatus) {
        this.hostelStatus = hostelStatus;
    }

    @Override
    public String getUserType() {
        return "Student";
    }
}
