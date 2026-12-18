import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        if (args.length < 2) {
            return;
        }
        File oldVer = new File(args[0]);
        File newVer = new File(args[1]);
        File modsDir = oldVer.getParentFile();

        for (int i = 0; i < 60 && oldVer.exists() && !oldVer.delete(); i++) {
            System.gc();
            Thread.sleep(1000L);
        }

        if (oldVer.exists()) {
            try {
                Files.delete(oldVer.toPath());
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }

        try {
            Path target = new File(modsDir, newVer.getName()).toPath();
            Files.move(newVer.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
