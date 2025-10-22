import java.util.*;
abstract class ReportGenerator {
    public final void generateReport(Map<String, Object> data, boolean wantSave) {
        loadData(data);
        processData();
        String content = formatReport();
        if (customerWantsSave(wantSave)) {
            saveReport(content);
        } else {
            System.out.println("[Есеп] Есепті сақтау өткізіліп кетті.");
        }
        postProcess();
    }
    protected abstract void loadData(Map<String, Object> data);
    protected abstract void processData();
    protected abstract String formatReport();
    protected abstract void saveReport(String content);
    protected boolean customerWantsSave(boolean wantSaveFlag) {
        return wantSaveFlag;
    }

    protected void postProcess() { }
}

class PdfReport extends ReportGenerator {
    private Map<String, Object> data;
    @Override protected void loadData(Map<String, Object> data){ this.data = data; System.out.println("[PDF] Мәліметтер жүктелді."); }
    @Override protected void processData(){ System.out.println("[PDF] Мәліметтер өңделді."); }
    @Override protected String formatReport(){
        System.out.println("[PDF] PDF форматына түрлендірілуде...");
        return "PDF_ЕСЕП: " + data.toString();
    }
    @Override protected void saveReport(String content){
        System.out.println("[PDF] PDF файлы сақталды (имитация). Мазмұн ұзындығы: " + content.length());
    }
}

class ExcelReport extends ReportGenerator {
    private Map<String, Object> data;
    @Override protected void loadData(Map<String, Object> data){ this.data = data; System.out.println("[Excel] Мәліметтер жүктелді."); }
    @Override protected void processData(){ System.out.println("[Excel] Мәліметтер кестелік түрде өңделді."); }
    @Override protected String formatReport(){
        System.out.println("[Excel] Excel форматында есеп дайындалуда...");
        StringBuilder sb = new StringBuilder();
        data.forEach((k,v)-> sb.append(k).append(",").append(v).append("\n"));
        return sb.toString();
    }
    @Override protected void saveReport(String content){
        System.out.println("[Excel] Есеп сақталды (имитация). Мазмұн:\n" + content);
    }
}

class HtmlReport extends ReportGenerator {
    private Map<String, Object> data;
    @Override protected void loadData(Map<String, Object> data){ this.data = data; System.out.println("[HTML] Мәліметтер жүктелді."); }
    @Override protected void processData(){ System.out.println("[HTML] Мәліметтер өңделді."); }
    @Override protected String formatReport(){
        System.out.println("[HTML] HTML форматында есеп дайындалуда...");
        StringBuilder sb = new StringBuilder("<html><body><h1>Есеп</h1><ul>");
        data.forEach((k,v)-> sb.append("<li>").append(k).append(": ").append(v).append("</li>"));
        sb.append("</ul></body></html>");
        return sb.toString();
    }
    @Override protected void saveReport(String content){
        System.out.println("[HTML] HTML файлы сақталды. Ұзындығы: " + content.length());
    }
    @Override protected void postProcess(){
        System.out.println("[HTML] Есеп алдын ала қарау сілтемесі жіберілді.");
    }
}

public class TemplateDemo {
    public static void main(String[] args){
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("Күні", "2025-10-21");
        data.put("Сатылым", 12345);
        data.put("Пайда", 2345);
        ReportGenerator pdf = new PdfReport();
        ReportGenerator excel = new ExcelReport();
        ReportGenerator html = new HtmlReport();
        System.out.println("\n--- PDF есебі (сақталады) ---");
        pdf.generateReport(data, true);
        System.out.println("\n--- Excel есебі (сақталмайды) ---");
        excel.generateReport(data, false);
        System.out.println("\n--- HTML есебі (сақталады) ---");
        html.generateReport(data, true);
    }
}
