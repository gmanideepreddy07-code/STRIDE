package app.stride.data;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.*;

@Entity(tableName="demo_messages")
public class DemoMessage {
 @PrimaryKey @NonNull public String id;
 @NonNull public String author;
 @NonNull public String body;
 public long createdAt;
 public boolean owned;
 public boolean liked;
 public boolean deleted;
 @Nullable public String replyTo;
 public DemoMessage(String id, String author, String body, long createdAt, boolean owned, boolean liked, boolean deleted, String replyTo) {
  this.id=id; this.author=author; this.body=body; this.createdAt=createdAt; this.owned=owned; this.liked=liked; this.deleted=deleted; this.replyTo=replyTo;
 }
}
