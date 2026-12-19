---
slug: /category/files
sidebar_position: 9
title: "Files"
sidebar_label: "Files"
description: "Work with file paths, traverse directories and choose how to read text, including large files and reverse line traversal."
keywords: ["Cobble", "Java", "Files", "RandomFile", "IOUtils", "File", "ResourcesUtils", "FilenameUtils", "FileUtils", "ReversedLinesFileReader"]
omitLead: true
---

File utilities work with paths, directories and file content on disk. They locate files, filter directory entries and read selected byte ranges or trailing lines.

## Classes and usage {#usage}

- `ResourcesUtils` — Locate resources and open streams through a class loader. [Classpath resource names](filename.md#resource)
- `FilenameUtils` — Extract names and extensions, combine paths and normalize separators. [Parse file names](filename.md) · [Normalize a path](filename.md#normalize)
- `FileUtils` — Walk and filter directories, detect symbolic links and clean up files. [Walk directories](files.md)
- `FileUtils` — Remove directory contents or the entire temporary directory. [Clean a temporary directory](clean-dir.md)
- `FileUtils` — Read and write bytes, lines or text in a specified encoding. [Access text files](file-text.md)
- `FileUtils` — Choose an encoding, line ending and append mode. [Append lines to a file](file-lines.md)
- `RandomFile` — Read a file segment from a byte offset. [Read file segments](large-files.md)
- `ReversedLinesFileReader` — Read lines backwards from the end of a file. [Read logs backwards](reverse-lines.md)
