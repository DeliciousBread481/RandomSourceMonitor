package com.deliciousbread481.randomsourcemonitor;  
  
import com.mojang.logging.LogUtils;  
import net.minecraftforge.fml.CrashReportCallables;  
import net.minecraftforge.fml.common.Mod;  
import org.slf4j.Logger;  
  
import java.util.UUID;  
  
@Mod(RandomSourceMonitor.MODID)  
public class RandomSourceMonitor {  
    public static final String MODID = "randomsourcemonitor";  
    private static final Logger LOGGER = LogUtils.getLogger();  
      
    private static final ThreadLocal<String> currentTraceId = new ThreadLocal<>();  
      
    public RandomSourceMonitor() {  
        CrashReportCallables.registerCrashCallable("RandomSourceMonitor Trace ID", () -> {  
            String traceId = currentTraceId.get();  
            return traceId != null ? traceId : "No active trace";  
        });  
          
        LOGGER.info("RandomSourceMonitor mod loaded");  
    }  
      
    public static void setCurrentTraceId(String traceId) {  
        currentTraceId.set(traceId);  
    }  
      
    public static String getCurrentTraceId() {  
        return currentTraceId.get();  
    }  
      
    public static void clearTraceId() {  
        currentTraceId.remove();  
    }  
}