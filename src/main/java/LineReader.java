import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class LineReader {
    private final BufferedReader reader;
    private final long timeoutMs;
    private final ExecutorService executor;
    
    public LineReader(InputStream inputStream, long timeoutMs) {
        this.reader = new BufferedReader(new InputStreamReader(inputStream));
        this.timeoutMs = timeoutMs;
        this.executor = Executors.newSingleThreadExecutor();
    }
    
    public List<String> readLines(int numLines) {
        List<String> lines = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        
        try {
            for (int i = 0; i < numLines; i++) {
                long remainingTime = timeoutMs - (System.currentTimeMillis() - startTime);
                if (remainingTime <= 0) {
                    break;
                }
                
                Future<String> future = executor.submit(() -> {
                    try {
                        return reader.readLine();
                    } catch (IOException e) {
                        return null;
                    }
                });
                
                try {
                    String line = future.get(remainingTime, TimeUnit.MILLISECONDS);
                    if (line == null) {
                        break;
                    }
                    lines.add(line);
                } catch (TimeoutException e) {
                    future.cancel(true);
                    break;
                } catch (InterruptedException | ExecutionException e) {
                    break;
                }
            }
        } catch (Exception e) {
            // Handle any unexpected exceptions
        }
        
        return lines;
    }
    
    public void close() throws IOException {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
        reader.close();
    }
}