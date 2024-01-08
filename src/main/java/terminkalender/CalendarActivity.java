package terminkalender;

import java.time.ZonedDateTime;

public class CalendarActivity {
    private ZonedDateTime date;
    private String name;
    private Integer serviceNo;


    public CalendarActivity(ZonedDateTime date, String name, Integer serviceNo) {
        this.date = date;
        this.name = name;
        this.serviceNo = serviceNo;
    }

    public ZonedDateTime getDate() {
        return date;
    }

    public void setDate(ZonedDateTime date) {
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getServiceNo() {
        return serviceNo;
    }

    public void setServiceNo(Integer serviceNo) {
        this.serviceNo = serviceNo;
    }

    @Override
    public String toString() {
        return "CalendarActivitiy{" +
                "date=" + date +
                ", name='" + name + '\'' +
                ", serviceNo= " + serviceNo +
                "}";
    }
}
