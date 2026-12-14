package wagon;

import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

/** Пишет в лог начало и результат каждого теста. */
public class TestLogger implements BeforeEachCallback, TestWatcher {

    private static final Logger LOGGER = LogManager.getLogger(TestLogger.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        LOGGER.info("START: {}", name(context));
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        LOGGER.info("SUCCESS: {}", name(context));
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        LOGGER.error("FAIL: {}", name(context), cause);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        LOGGER.warn("BREAK: {}", name(context), cause);
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        LOGGER.warn("OFF: {}", name(context));
    }

    private String name(ExtensionContext context) {
        return context.getRequiredTestClass().getSimpleName() + " / " + context.getDisplayName();
    }
}
