package app.stride.data;
import androidx.annotation.NonNull;
import androidx.room.*;

@Entity(tableName="demo_challenge_drafts")
public class DemoChallengeDraft {
 @PrimaryKey @NonNull public String id;
 @NonNull public String title;
 @NonNull public String description;
 @NonNull public String pillar;
 @NonNull public String format;
 @NonNull public String participants;
 @NonNull public String teamOne;
 @NonNull public String start;
 @NonNull public String end;
 public int dailyCap;
 @NonNull public String banner;
 public DemoChallengeDraft(String id,String title,String description,String pillar,String format,String participants,String teamOne,String start,String end,int dailyCap,String banner) {
  this.id=id;this.title=title;this.description=description;this.pillar=pillar;this.format=format;this.participants=participants;this.teamOne=teamOne;this.start=start;this.end=end;this.dailyCap=dailyCap;this.banner=banner;
 }
}
