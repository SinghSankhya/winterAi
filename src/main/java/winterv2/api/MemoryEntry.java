package winterv2.api;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class MemoryEntry{
        long sequenceId;
        Instant timestamp;
        Message message;
}
