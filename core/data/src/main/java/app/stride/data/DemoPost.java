package app.stride.data;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName="demo_posts")
public class DemoPost {
    @PrimaryKey @NonNull public String id;
    @NonNull public String author;
    @NonNull public String body;
    public long createdAt;
    public int cheers;
    public boolean liked;
    public boolean owned;
    public DemoPost(String id, String author, String body, long createdAt, int cheers, boolean liked, boolean owned) { this.id=id; this.author=author; this.body=body; this.createdAt=createdAt; this.cheers=cheers; this.liked=liked; this.owned=owned; }
}
