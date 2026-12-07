//import javax.management.Notification;
import Notification.emailNotification;
import Notification.popupNotification;
import Notification.Notification;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;

public class Main {
    public static void main(String[] args) {
        Notification notification=new popupNotification();
        orderService order = new orderService();
        order.setNotification(notification);
        order.orderNow();
    }
}

// A class should ask what it needs and not
// build everything itself