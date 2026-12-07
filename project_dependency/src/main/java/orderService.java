import Notification.Notification;
import org.springframework.stereotype.Component;

//@Component
public class orderService {

    Notification notification ;


    public orderService(Notification notification) {
        this.notification = notification;
    }

    public orderService(){}

    public void setNotification(Notification notification) {
        this.notification = notification;
    }

    public void orderNow() {
        System.out.println("Order Created");
        notification.sendMessage();
    }

}