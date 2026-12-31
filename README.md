# JRest
A Declarative Java Rest Client developed on the lines of Spring Feign Client

For more information please visit [the website][1].

## How to use
This library is available on Maven Central Repository. You can add the following dependency to your `pom.xml` file.
### Maven Dependency
```xml
<dependency>
    <groupId>io.github.animo93</groupId>
    <artifactId>jrest</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Choose the request path at runtime

Use an empty endpoint and a single `@URL String` instead of a fixed path or `@Path` placeholders.

```java
@REQUEST(endpoint = "", type = HTTP_METHOD.GET)
APIResponse<String> get(@URL String path, @Query("page") String page);
```

With a base URL of `https://example.org/api/`, calling `get("/groups", "2")`
requests `https://example.org/api/groups?page=2`. The path may include an
encoded query string. Absolute URLs, network-path references and fragments are rejected.

License
=======

MIT License
Copyright (c) 2020 Animesh Mohanty

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

 [1]: https://animo93.github.io/JRest/
