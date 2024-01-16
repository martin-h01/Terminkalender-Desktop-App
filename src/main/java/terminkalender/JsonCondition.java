package terminkalender;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JsonCondition {
    private String weatherCondition;
    private String icon;
    private long code;

    @JsonProperty("text")
    public String getText() {
        return weatherCondition;
    }

    @JsonProperty("text")
    public void setText(String value) {
        this.weatherCondition = value;
    }

    @JsonProperty("icon")
    public String getIcon() {
        return icon;
    }

    @JsonProperty("icon")
    public void setIcon(String value) {
        this.icon = value;
    }

    @JsonProperty("code")
    public long getCode() {
        return code;
    }

    @JsonProperty("code")
    public void setCode(long value) {
        this.code = value;
    }
}
