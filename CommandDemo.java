import java.util.*;
interface Command {
    void execute();
    void undo();
}

// Егер слот бос болса
class NoCommand implements Command {
    public void execute() { System.out.println("[Бос слот] Бұл батырмаға команда тағайындалмаған."); }
    public void undo() { System.out.println("[Бос слот] Болдырмайтын ештеңе жоқ."); }
}

// Құрылғылар (Ресиверлер)
class Light {
    private String location;
    private boolean on = false;
    Light(String location){ this.location = location; }
    void on(){ on = true; System.out.println(location + " шамы қосылды."); }
    void off(){ on = false; System.out.println(location + " шамы сөндірілді."); }
    boolean isOn(){ return on; }
}

class TV {
    private boolean on = false;
    void on(){ on = true; System.out.println("Теледидар қосылды."); }
    void off(){ on = false; System.out.println("Теледидар сөндірілді."); }
    void setChannel(int ch){ System.out.println("Теледидар арнасы " + ch + "-ге ауыстырылды."); }
}

class AirConditioner {
    private boolean on = false;
    private int temp = 24;
    void on(){ on = true; System.out.println("Кондиционер қосылды (" + temp + "°C)."); }
    void off(){ on = false; System.out.println("Кондиционер сөндірілді."); }
    void setTemperature(int t){ temp = t; System.out.println("Кондиционер температурасы " + temp + "°C болып орнатылды."); }
    int getTemp(){ return temp; }
}

// Нақты командалар
class LightOnCommand implements Command {
    private Light light;
    LightOnCommand(Light light){ this.light = light; }
    public void execute(){ light.on(); }
    public void undo(){ light.off(); }
}

class LightOffCommand implements Command {
    private Light light;
    LightOffCommand(Light light){ this.light = light; }
    public void execute(){ light.off(); }
    public void undo(){ light.on(); }
}

class TVOnCommand implements Command {
    private TV tv;
    TVOnCommand(TV tv){ this.tv = tv; }
    public void execute(){ tv.on(); tv.setChannel(1); }
    public void undo(){ tv.off(); }
}

class TVOffCommand implements Command {
    private TV tv;
    TVOffCommand(TV tv){ this.tv = tv; }
    public void execute(){ tv.off(); }
    public void undo(){ tv.on(); }
}

class ACOnCommand implements Command {
    private AirConditioner ac;
    private int prevTemp;
    ACOnCommand(AirConditioner ac){ this.ac = ac; }
    public void execute(){ prevTemp = ac.getTemp(); ac.on(); }
    public void undo(){ ac.off(); ac.setTemperature(prevTemp); }
}

class ACOffCommand implements Command {
    private AirConditioner ac;
    ACOffCommand(AirConditioner ac){ this.ac = ac; }
    public void execute(){ ac.off(); }
    public void undo(){ ac.on(); }
}

class SetACTempCommand implements Command {
    private AirConditioner ac;
    private int newTemp;
    private int prevTemp;
    SetACTempCommand(AirConditioner ac, int temp){ this.ac = ac; this.newTemp = temp; }
    public void execute(){ prevTemp = ac.getTemp(); ac.setTemperature(newTemp); }
    public void undo(){ ac.setTemperature(prevTemp); }
}

// Макрокоманда
class MacroCommand implements Command {
    private List<Command> commands;
    MacroCommand(List<Command> commands){ this.commands = commands; }
    public void execute(){
        System.out.println("[Макрокоманда] Барлық командалар бірден орындалады...");
        for(Command c : commands) c.execute();
    }
    public void undo(){
        System.out.println("[Макрокоманда] Барлық командалар кері қайтарылады...");
        ListIterator<Command> it = commands.listIterator(commands.size());
        while(it.hasPrevious()) it.previous().undo();
    }
}

// Пульт (қашықтан басқару)
class RemoteControl {
    private Command[] onCommands;
    private Command[] offCommands;
    private Stack<Command> undoStack = new Stack<>();
    private Stack<Command> redoStack = new Stack<>();
    RemoteControl(int slots){
        onCommands = new Command[slots];
        offCommands = new Command[slots];
        Command no = new NoCommand();
        for(int i=0;i<slots;i++){ onCommands[i] = no; offCommands[i] = no; }
    }
    void setCommand(int slot, Command onCommand, Command offCommand){
        if(slot < 0 || slot >= onCommands.length) {
            System.out.println("Мұндай слот жоқ!");
            return;
        }
        onCommands[slot] = onCommand != null ? onCommand : new NoCommand();
        offCommands[slot] = offCommand != null ? offCommand : new NoCommand();
    }
    void pressOn(int slot){
        if(validSlot(slot)){
            onCommands[slot].execute();
            undoStack.push(onCommands[slot]);
            redoStack.clear();
        } else emptySlot(slot);
    }
    void pressOff(int slot){
        if(validSlot(slot)){
            offCommands[slot].execute();
            undoStack.push(offCommands[slot]);
            redoStack.clear();
        } else emptySlot(slot);
    }
    void pressUndo(){
        if(undoStack.isEmpty()){ System.out.println("[Пульт] Болдырмайтын ештеңе жоқ."); return; }
        Command c = undoStack.pop();
        c.undo();
        redoStack.push(c);
    }
    void pressRedo(){
        if(redoStack.isEmpty()){ System.out.println("[Пульт] Қайталауға ештеңе жоқ."); return; }
        Command c = redoStack.pop();
        c.execute();
        undoStack.push(c);
    }
    private boolean validSlot(int slot){
        return slot >= 0 && slot < onCommands.length && !(onCommands[slot] instanceof NoCommand && offCommands[slot] instanceof NoCommand);
    }
    private void emptySlot(int slot){
        System.out.println("[Пульт] " + slot + " слот бос немесе жарамсыз.");
    }
    public String toString(){
        StringBuilder sb = new StringBuilder("\n--- Пульт параметрлері ---\n");
        for(int i=0;i<onCommands.length;i++){
            sb.append("[Слот ").append(i).append("] Қосу: ").append(onCommands[i].getClass().getSimpleName())
                    .append(" | Сөндіру: ").append(offCommands[i].getClass().getSimpleName()).append("\n");
        }
        return sb.toString();
    }
}

// Демонстрация
public class CommandDemo {
    public static void main(String[] args){
        Light light = new Light("Қонақ бөлме");
        TV tv = new TV();
        AirConditioner ac = new AirConditioner();

        // Командалар жасаймыз
        LightOnCommand lightOn = new LightOnCommand(light);
        LightOffCommand lightOff = new LightOffCommand(light);
        TVOnCommand tvOn = new TVOnCommand(tv);
        TVOffCommand tvOff = new TVOffCommand(tv);
        ACOnCommand acOn = new ACOnCommand(ac);
        ACOffCommand acOff = new ACOffCommand(ac);
        SetACTempCommand acSet22 = new SetACTempCommand(ac, 22);

        // Пульт құрамыз
        RemoteControl remote = new RemoteControl(4);
        remote.setCommand(0, lightOn, lightOff);
        remote.setCommand(1, tvOn, tvOff);
        remote.setCommand(2, acOn, acOff);

        System.out.println(remote);

        // Батырмаларды басу
        remote.pressOn(0);    // шам қосылады
        remote.pressOff(0);   // шам сөнеді
        remote.pressUndo();   // соңғы әрекет болдырылмайды (шам қайта қосылады)
        remote.pressRedo();   // қайта сөндіріледі

        // Макрокоманда
        List<Command> movieMode = Arrays.asList(tvOn, acSet22, lightOn);
        MacroCommand macro = new MacroCommand(movieMode);
        remote.setCommand(3, macro, new NoCommand());
        remote.pressOn(3);    // бәрі бірге орындалады
        remote.pressUndo();   // бәрі кері қайтарылады
    }
}

