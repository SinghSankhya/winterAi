package winterv2.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class Usage {

    @JsonProperty("prompt_tokens")
    long promptTokens;

    @JsonProperty("completion_tokens")
    long completionTokens;

    @JsonProperty("total_tokens")
    long totalTokens;

    BigDecimal cost;

}
