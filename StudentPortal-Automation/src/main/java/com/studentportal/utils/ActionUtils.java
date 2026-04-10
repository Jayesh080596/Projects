package com.studentportal.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * Wraps Selenium {@link Actions} for complex user gestures.
 */
public class ActionUtils {

    private static final Logger  log     = LogManager.getLogger(ActionUtils.class);
    private final        Actions actions;

    public ActionUtils(WebDriver driver) {
        this.actions = new Actions(driver);
    }

    public void hover(WebElement element) {
        log.debug("Hovering over element: {}", element.getTagName());
        actions.moveToElement(element).perform();
    }

    public void doubleClick(WebElement element) {
        log.debug("Double-clicking element");
        actions.doubleClick(element).perform();
    }

    public void rightClick(WebElement element) {
        log.debug("Right-clicking element");
        actions.contextClick(element).perform();
    }

    public void dragAndDrop(WebElement source, WebElement target) {
        log.debug("Drag-and-drop");
        actions.dragAndDrop(source, target).perform();
    }

    public void clickAndHold(WebElement element) {
        actions.clickAndHold(element).perform();
    }

    public void release() {
        actions.release().perform();
    }

    public void sendKeysToActive(CharSequence... keys) {
        actions.sendKeys(keys).perform();
    }

    public void pressEnter(WebElement element) {
        actions.click(element).sendKeys(Keys.ENTER).perform();
    }

    public void pressTab(WebElement element) {
        actions.click(element).sendKeys(Keys.TAB).perform();
    }

    public void clearAndType(WebElement element, String text) {
        actions.click(element)
               .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
               .sendKeys(text)
               .perform();
    }

    public void scrollToElement(WebElement element) {
        actions.scrollToElement(element).perform();
    }
}
