#!/usr/bin/env python3
"""Cuts MainActivity.Binds out of MainActivity.java into its own file, so the test runs the app's own code.
load, save and describe (org.json, which a PC JVM doesn't have) are left out. Usage: extract_binds.py MainActivity.java OUT.java"""
import sys

def block(src, start):
    """The text from start's first '{' to its matching '}', both included."""
    i = src.index('{', start)
    depth, j = 0, i
    while True:
        if src[j] == '{':
            depth += 1
        elif src[j] == '}':
            depth -= 1
            if depth == 0:
                return i, j + 1
        j += 1

src = open(sys.argv[1], encoding='utf-8').read()
head = src.index('static final class Binds {')
a, b = block(src, head)
body = src[head:b]
for sig in ('void load(String json)', 'String save()', 'String describe()'):
    k = body.index(sig)
    s, e = block(body, k)
    body = body[:k] + body[e:]
body = body.replace('static final class Binds', 'final class Binds', 1)
open(sys.argv[2], 'w', encoding='utf-8').write('package com.jack.somdual;\nimport android.view.KeyEvent;\nimport java.util.*;\n' + body + '\n')
