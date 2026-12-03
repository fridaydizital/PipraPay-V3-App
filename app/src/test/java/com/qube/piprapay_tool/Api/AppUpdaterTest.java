package com.qube.piprapay_tool.Api;
import com.qube.piprapay_tool.Utils.AppUpdater;
import org.junit.Test;
import static org.junit.Assert.*;
public class AppUpdaterTest {
 @Test public void updateOnlyForNewerRelease() {
  assertTrue(AppUpdater.isNewerVersion("3.0.0", "3.1.1"));
  assertTrue(AppUpdater.isNewerVersion("3.1.9", "3.1.10"));
  assertFalse(AppUpdater.isNewerVersion("3.1.1", "3.1.1"));
  assertFalse(AppUpdater.isNewerVersion("3.1.2", "3.1.1"));
  assertFalse(AppUpdater.isNewerVersion("3.1.1", "invalid"));
 }
}
