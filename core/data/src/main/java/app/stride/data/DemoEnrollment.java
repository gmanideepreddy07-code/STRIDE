package app.stride.data;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName="demo_enrollments")
public class DemoEnrollment {
    @PrimaryKey @NonNull public String id;
    public DemoEnrollment(String id) { this.id=id; }
}
