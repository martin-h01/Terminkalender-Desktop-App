package terminkalender;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class CalendarActivity implements Serializable {
    private ZonedDateTime date;
    private String name;


    public CalendarActivity(ZonedDateTime date, String name) {
        this.date = date;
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

