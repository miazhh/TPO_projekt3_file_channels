package zad1;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;


public class Futil {
    public static void processDir(String dirName, String resultFileName) {
        Path startPath = Paths.get(dirName);
        Path resultPath = Paths.get(resultFileName);

        Charset inputCharset = Charset.forName("Cp1250");
        Charset outputCharset = StandardCharsets.UTF_8;

        try(FileChannel outputChannel = FileChannel.open(resultPath, StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.WRITE)){
            Files.walkFileTree(startPath, new SimpleFileVisitor<Path>(){
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException{
                    if(Files.isRegularFile(file) && !file.getFileName().toString().startsWith(".")){
                        try(FileChannel inputChannel = FileChannel.open(file, StandardOpenOption.READ)){
                            ByteBuffer buffer = ByteBuffer.allocate(2048);
                            while(inputChannel.read(buffer) != -1){
                                buffer.flip();
                                CharBuffer charBuffer = inputCharset.decode(buffer);
                                ByteBuffer outputBuffer = outputCharset.encode(charBuffer);

                                while(outputBuffer.hasRemaining()){
                                    outputChannel.write(outputBuffer);
                                }

                                buffer.clear();
                            }
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exception){
                    return FileVisitResult.CONTINUE;
                }
            });
        }catch (IOException e){
            System.out.println("Błąd podczas przetwarzania plików z katalogu "+ dirName + ": " + e.getMessage());
            e.printStackTrace();
        }

    }
}
