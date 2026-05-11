package com.deliciousbread481.randomsourcemonitor.mixin;  
  
import com.deliciousbread481.randomsourcemonitor.RandomSourceMonitor;  
import org.spongepowered.asm.mixin.Mixin;  
import org.spongepowered.asm.mixin.injection.At;  
import org.spongepowered.asm.mixin.injection.Inject;  
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;  
  
import java.io.FileWriter;  
import java.io.IOException;  
import java.io.PrintWriter;  
import java.io.StringWriter;  
import java.nio.file.Path;  
import java.nio.file.Paths;  
import java.time.LocalDateTime;  
import java.time.format.DateTimeFormatter;  
import java.util.UUID;  
  
@Mixin(targets = "net.minecraft.world.level.levelgen.LegacyRandomSource")  
public class LegacyRandomSourceMixin {  
      
    private static final Path LOG_FILE = Paths.get("random_source_monitor.log");  
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");  
      
    @Inject(method = "m_64707_", at = @At("HEAD"), cancellable = false)  
    private void onNextInt(CallbackInfoReturnable<Integer> cir) {  
        String traceId = UUID.randomUUID().toString();  
        RandomSourceMonitor.setCurrentTraceId(traceId);  
          
        Thread currentThread = Thread.currentThread();  
        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);  
          
        StringWriter stackTraceWriter = new StringWriter();  
        PrintWriter printWriter = new PrintWriter(stackTraceWriter);  
        new Throwable().printStackTrace(printWriter);  
        String stackTrace = stackTraceWriter.toString();  
          
        StringBuilder logEntry = new StringBuilder();  
        logEntry.append("=== RandomSource Call ===\n");  
        logEntry.append("Trace ID: ").append(traceId).append("\n");  
        logEntry.append("Timestamp: ").append(timestamp).append("\n");  
        logEntry.append("Thread: ").append(currentThread.getName())  
                .append(" (ID: ").append(currentThread.getId()).append(")\n");  
        logEntry.append("Stack Trace:\n").append(stackTrace).append("\n");  
          
        writeLog(logEntry.toString());  
    }  
      
    private static synchronized void writeLog(String entry) {  
        try (FileWriter writer = new FileWriter(LOG_FILE.toFile(), true)) {  
            writer.write(entry);  
        } catch (IOException e) {  
            System.err.println("Failed to write to random_source_monitor.log:");  
            System.err.println(entry);  
            e.printStackTrace();  
        }  
    }  
}