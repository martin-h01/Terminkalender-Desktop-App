package terminkalender;

import java.io.Serializable;
import java.time.*;

public class CalendarActivity implements Serializable {
    private ZonedDateTime date;
    private String name;




    public CalendarActivity(ZonedDateTime date, String name) {
        this.date = date;
        this.name = name;
    }
    public CalendarActivity(LocalDate date, String name,int hour,int minute) {
        LocalTime time = LocalTime.of(hour, minute);
        this.date = ZonedDateTime.of(date,time,ZoneId.systemDefault());
        this.name = name;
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


    @Override
    public String toString() {
        return "CalendarActivitiy{" +
                "date= " + date.getDayOfMonth() + "," + date.getMonth() + "," + date.getYear()
                + " Name= " + name;

    }
}

