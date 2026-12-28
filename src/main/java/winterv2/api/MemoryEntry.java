package winterv2.api;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;

@Getter
@Setter
@ToString
public class MemoryEntry{
        long sequenceId;
        Instant timestamp;
        Message message;
}
