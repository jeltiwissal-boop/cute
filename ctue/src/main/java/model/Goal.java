package model;

public class Goal {
    private long id;
    private String scope;       // DAY, WEEK, MONTH, YEAR
    private String title;
    private boolean done;
    private java.time.LocalDate targetDate;
    private int orderIdx;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }

    public java.time.LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(java.time.LocalDate targetDate) { this.targetDate = targetDate; }

    public int getOrderIdx() { return orderIdx; }
    public void setOrderIdx(int orderIdx) { this.orderIdx = orderIdx; }
}
