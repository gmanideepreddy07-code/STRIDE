package app.stride.data;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName="demo_profiles")
public class DemoProfile {
    @PrimaryKey @NonNull public String id;
    @NonNull public String name;
    @NonNull public String device;
    public DemoProfile(String id, String name, String device) { this.id=id; this.name=name; this.device=device; }
}
