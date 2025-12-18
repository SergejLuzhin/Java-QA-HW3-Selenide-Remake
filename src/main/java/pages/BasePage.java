package pages;

import context.TestContext;

public class BasePage {

    public TestContext context;

    public BasePage() {
        this.context = TestContext.getInstance();
    }
}
