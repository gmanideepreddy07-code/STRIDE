package app.stride.data;
import androidx.room.*;
@Entity(tableName="demo_days")
public class DemoDay {
 @PrimaryKey public int dayIndex;
 public int steps;
 public int sleepMinutes;
 public DemoDay(int dayIndex,int steps,int sleepMinutes) { this.dayIndex=dayIndex;this.steps=steps;this.sleepMinutes=sleepMinutes; }
}
