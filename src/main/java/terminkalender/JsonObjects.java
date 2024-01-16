package terminkalender;
import com.fasterxml.jackson.annotation.*;

public class JsonObjects {
    private JsonWeatherLocationInfo location;
    private JsonObjectProperties current;

    @JsonProperty("location")
    public JsonWeatherLocationInfo getLocation() { return location; }
    @JsonProperty("location")
    public void setLocation(JsonWeatherLocationInfo value) { this.location = value; }

    @JsonProperty("current")
    public JsonObjectProperties getCurrent() { return current; }
    @JsonProperty("current")
    public void setCurrent(JsonObjectProperties value) { this.current = value; }
}


// Location.java

