package app.stride.data;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName="demo_meta")
public class DemoMeta {
    @PrimaryKey @NonNull public String id;
    public DemoMeta(String id) { this.id=id; }
}
