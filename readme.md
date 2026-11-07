# Steganography Software F5

F5 图像隐写算法的 Java 示例，可将文件嵌入 JPEG 图像，并用口令提取隐藏内容。此版本包含新版 JDK 兼容性修复，已在 JDK 21 上测试。

[![Gitter](https://badges.gitter.im/Join Chat.svg)](https://gitter.im/matthewgao/F5-steganography?utm_source=badge&utm_medium=badge&utm_campaign=pr-badge&utm_content=badge)

This package is meant to demonstrate a new steganographic algorithm.  It
is a very preliminary version to embed files into true colour BMP, GIF,
or JPEG images.  To have secure steganography choose a good passphrase.
It is also recommended to scan a new carrier image in true colour BMP format
for every new steganographic message.  Delete the carrier BMP after you
created the lossy compressed steganogram.

The attacks presented on the third Workshop on Information Hiding are not
successful with F5.
http://wwwrn.inf.tu-dresden.de/~westfeld/attacks.html

## How to run
To run this software you need a Java runtime environment.  There are two
shell scripts to demonstrate what you can do with this software:

e (stands for encrypt)
This is the embedding script merging the two files bandits.bmp and
bin.noise to one single file bandits.jpg.  This JPEG image is the data
to delivered.  The receiver of this file can extract the hidden message
using the second script

d (stands for decrypt)
which extracts a file output.txt from bandits.jpg.  Output.txt and
bin.noise are equal.

To run this software from a DOS prompt you have e.bat and d.bat.  To run
it with Microsoft's c:\windows\jview.exe you have ms_e.bat and ms_d.bat.

I make no warranty about the usability of this code.  It is for
educational purposes and should be regarded as such.

Best regards,

Andreas Westfeld
westfeld@inf.tu-dresden.de
http://www.inf.tu-dresden.de/~aw4


## Docker

You can run the code in a small container image. This spares you from
having to install java dependencies locally.

To do so, check out the repository

```
git clone git@github.com:matthewgao/F5-steganography.git
cd F5-steganography
```

Now go ahead and build the image locally:

```
docker build -f F5-steganography .
```

Once the build has finished, you can move to any folder, that contains
the image, you want to target and run your image

```
docker run -ti --rm -v -v "$(pwd):/usr/src/myapp/files F5-steganography /bin/bash
```
Now you are inside the container can can run commands like 

```
java -mx40M Extract files/myfile.jpg -p pleasechangethispassphrasetoyourown
``` 


Branch Notes

HuffmanDecode.java
Fixed an issues with it hanging if given a progressive JPEG. This is what
was causing that "Nf weder 1 noch 3" error. Now just throws IOException.

JpegEncoder.java and Embed,java
Changed the default comment to throw off suspicion. Now lies and claims to
be the product of a popular PHP jpeg lib.

## JDK 21 Compatibility Fix

This fork fixes the `IllegalAccessError` thrown on JDK 9+ when running the
original code:

```
java.lang.IllegalAccessError: class crypt.F5Random cannot access class
sun.security.provider.SecureRandom ... because module java.base does not
export sun.security.provider to unnamed module
```

Changes made:

- `crypt/F5Random.java`: replaced the JDK-internal class
  `sun.security.provider.SecureRandom` with the standard
  `java.security.SecureRandom` (SHA1PRNG algorithm). The pseudo-random
  sequence remains deterministic: embedding and extracting with the same
  password reproduce the same sequence, as long as both sides run on the
  same JDK generation.
- `james/Jpeg.java`: fixed a constructor mismatch (`JpegEncoder` expects
  4 arguments, `null` comment was missing).
- `crypt/Permutation.java`: fixed a stray non-ASCII byte in a comment that
  broke compilation.
- `Extract.java`: extracted content is now also printed to the console
  (plain text as UTF-8, binary as HEX + ASCII dump).

Build with JDK 9+ (tested on JDK 21):

```
javac -encoding GBK crypt/*.java james/*.java image/*.java ortega/*.java Embed.java Extract.java
```

Note: the old source files use GBK-encoded comments, so `-encoding GBK` is
required on JDK 18+ (which defaults to UTF-8).

Note: the SHA1PRNG sequence may differ between JDK generations, so embed
and extract should be done on the same JDK version. 
