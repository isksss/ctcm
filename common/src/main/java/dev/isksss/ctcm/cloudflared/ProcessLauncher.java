package dev.isksss.ctcm.cloudflared;

import java.io.IOException;
import java.util.List;

public interface ProcessLauncher {
    ProcessHandleRef start(List<String> command) throws IOException;
}
