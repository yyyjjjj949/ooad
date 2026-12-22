package com.cdwy.permission.infrastructure.logging.mongo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** FR-46、NFR-11：Mongo 日志异步工作线程必须注册显式未捕获异常处理器。 */
class MongoJournalTests {
  /** 验证 MongoJournal 创建的后台线程配置了非 ThreadGroup 的未捕获异常处理器且不会抛错。 */
  @Test
  @Tag("异常")
  @DisplayName("FR-46 Mongo 日志线程必须注册显式未捕获异常处理器")
  void FR46_workerThreadRegistersExplicitUncaughtExceptionHandler() throws Exception {
    MongoJournal journal = new MongoJournal(null, null);
    try {
      Field field = MongoJournal.class.getDeclaredField("writer");
      field.setAccessible(true);
      ThreadPoolExecutor executor = (ThreadPoolExecutor) field.get(journal);
      ThreadFactory factory = executor.getThreadFactory();
      Thread worker = factory.newThread(() -> {});
      Thread.UncaughtExceptionHandler handler = worker.getUncaughtExceptionHandler();
      assertNotNull(handler);
      assertFalse(handler instanceof ThreadGroup);
      assertDoesNotThrow(() -> handler.uncaughtException(worker, new IllegalStateException("boom")));
    } finally {
      journal.stop();
    }
  }
}
