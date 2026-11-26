import java.util.List;
import javax.swing.SwingUtilities;

public class ContentService {
    private final ContentDAO dao = new ContentDAO();

    public interface ListCallback {
        void onSuccess(List<Content> contents);
        void onError(Exception error);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(Exception error);
    }

    // SELECT berjalan pada thread terpisah, hasilnya dikembalikan ke Swing EDT.
    public void loadAll(ListCallback callback) {
        new Thread(() -> {
            try {
                List<Content> data = dao.getAll();
                SwingUtilities.invokeLater(() -> callback.onSuccess(data));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> callback.onError(ex));
            }
        }, "REELLOG-Load-Thread").start();
    }

    public void save(Content content, ActionCallback callback) {
        new Thread(() -> runAction(() -> dao.insert(content), callback),
                "REELLOG-Insert-Thread").start();
    }

    public void update(Content content, ActionCallback callback) {
        new Thread(() -> runAction(() -> dao.update(content), callback),
                "REELLOG-Update-Thread").start();
    }

    public void delete(int id, ActionCallback callback) {
        new Thread(() -> runAction(() -> dao.delete(id), callback),
                "REELLOG-Delete-Thread").start();
    }

    private void runAction(SqlAction action, ActionCallback callback) {
        try {
            action.execute();
            SwingUtilities.invokeLater(callback::onSuccess);
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> callback.onError(ex));
        }
    }

    private interface SqlAction {
        void execute() throws Exception;
    }
}
