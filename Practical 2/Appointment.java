public class Appointment {
    private String date;
    private String time;
    private String person;
    private String description;

    public Appointment(String date, String time, String person, String description) {
        this.date = date;
        this.time = time;
        this.person = person;
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getPerson() {
        return person;
    }

    public void setPerson(String person) {
        this.person = person;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String desc) {
        this.description = desc;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Date: ").append(date).append("\n");
        sb.append("Time: ").append(time).append("\n");
        sb.append("Person: ").append(person).append("\n");
        sb.append("Description: ").append(description).append("\n");
        sb.append("-------------------------------------------\n");
        return sb.toString();

    }

}
