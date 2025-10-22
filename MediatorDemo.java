import java.util.*;
interface ChatMediator {
    void sendMessage(String msg, User user);
    void addUser(User user);
}

class ChatMediatorImpl implements ChatMediator {
    private List<User> users = new ArrayList<>();

    @Override
    public void addUser(User user) {
        users.add(user);
    }

    @Override
    public void sendMessage(String msg, User user) {
        for (User u : users) {
                      if (u != user) {
                u.receive(msg);
            }
        }
    }
}
abstract class User {
    protected ChatMediator mediator;
    protected String name;

    public User(ChatMediator mediator, String name) {
        this.mediator = mediator;
        this.name = name;
    }

    public abstract void send(String msg);
    public abstract void receive(String msg);
}
class ChatUser extends User {
    public ChatUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println(name + " отправил: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println(name + " получил: " + msg);
    }
}

public class MediatorDemo {
    public static void main(String[] args) {
        ChatMediator chat = new ChatMediatorImpl();

        User user1 = new ChatUser(chat, "Айдана");
        User user2 = new ChatUser(chat, "Арман");
        User user3 = new ChatUser(chat, "Асет");

        chat.addUser(user1);
        chat.addUser(user2);
        chat.addUser(user3);

        user1.send("Сәлем, бәріңізге!");
    }
}