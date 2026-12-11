import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

/**
 * Переносит наши заглушки Fabric API (net/fabricmc/**) в свой пакет внутри
 * нео-сборки и переписывает все ссылки на них.
 *
 * Зачем (issue #9): с Sinytra Connector настоящий Fabric API тоже грузится
 * модулем, и два модуля, экспортирующие один пакет (net.fabricmc.fabric.api.event…),
 * роняют запуск: «Modules mcfriend and fabric_api_base export package …».
 * После переноса в JAR мода нет ни одного класса в чужих пакетах.
 *
 * Использование: RelocateFabric <jar> — JAR переписывается на месте.
 */
public final class RelocateFabric {
    static final String ИЗ = "net/fabricmc/";
    static final String В = "net/donila/friend/neoforge/shim/fabricmc/";

    public static void main(String[] args) throws IOException {
        Path jar = Path.of(args[0]);
        Path tmp = jar.resolveSibling(jar.getFileName() + ".relocating");
        Remapper remapper = new Remapper() {
            @Override
            public String map(String name) {
                return name.startsWith(ИЗ) ? В + name.substring(ИЗ.length()) : name;
            }
        };
        int перенесено = 0;
        Set<String> были = new HashSet<>();
        try (ZipFile in = new ZipFile(jar.toFile());
             ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(tmp))) {
            var entries = in.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                byte[] data;
                try (InputStream is = in.getInputStream(e)) {
                    data = is.readAllBytes();
                }
                if (name.endsWith(".class")) {
                    ClassReader reader = new ClassReader(data);
                    ClassWriter writer = new ClassWriter(0);
                    reader.accept(new ClassRemapper(writer, remapper), 0);
                    data = writer.toByteArray();
                }
                if (name.startsWith(ИЗ)) {
                    name = В + name.substring(ИЗ.length());
                    if (!e.isDirectory()) {
                        ++перенесено;
                    }
                }
                if (!были.add(name)) {
                    continue;
                }
                ZipEntry n = new ZipEntry(name);
                n.setTime(e.getTime());
                out.putNextEntry(n);
                if (!e.isDirectory()) {
                    out.write(data);
                }
                out.closeEntry();
            }
        }
        // Проверка: в JAR не осталось ни имён, ни ссылок на net/fabricmc.
        try (ZipFile check = new ZipFile(tmp.toFile())) {
            var entries = check.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                if (e.getName().startsWith(ИЗ)) {
                    throw new IllegalStateException("остался класс " + e.getName());
                }
                if (e.getName().endsWith(".class")) {
                    byte[] data;
                    try (InputStream is = check.getInputStream(e)) {
                        data = is.readAllBytes();
                    }
                    if (new String(data, StandardCharsets.ISO_8859_1).contains(ИЗ)) {
                        throw new IllegalStateException("осталась ссылка на " + ИЗ + " в " + e.getName());
                    }
                }
            }
        }
        Files.move(tmp, jar, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("RelocateFabric: перенесено " + перенесено + " классов в " + В);
    }
}
