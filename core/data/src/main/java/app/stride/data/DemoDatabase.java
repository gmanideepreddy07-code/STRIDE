package app.stride.data;
import androidx.room.*;
@Database(entities={DemoProfile.class,DemoPost.class,DemoEnrollment.class,DemoMeta.class,DemoDay.class,DemoMessage.class,DemoChallengeDraft.class},version=3,exportSchema=true,autoMigrations={@AutoMigration(from=1,to=2),@AutoMigration(from=2,to=3)})
public abstract class DemoDatabase extends RoomDatabase { public abstract DemoDao demo(); }
