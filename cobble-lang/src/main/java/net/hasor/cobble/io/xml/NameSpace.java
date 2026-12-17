/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.hasor.cobble.io.xml;
/**
 * 一个命名空间内的当前路径。路径只包含该命名空间的元素及属性。
 * @author 赵永春 (zyc@hasor.net)
 */
public class NameSpace {
    private final String        uri;
    private final StringBuilder xpath;

    public NameSpace(String uri, String xpath) {
        this.uri = uri;
        this.xpath = new StringBuilder(xpath);
    }

    public String getUri() {
        return this.uri;
    }

    public String getXpath() {
        return this.xpath.toString();
    }

    void appendXPath(String name, boolean attribute) {
        if (this.xpath.length() == 0 || this.xpath.charAt(this.xpath.length() - 1) != '/') {
            this.xpath.append('/');
        }
        if (attribute) {
            this.xpath.append('@');
        }
        this.xpath.append(name);
    }

    void removeXPath() {
        this.xpath.setLength(Math.max(1, this.xpath.lastIndexOf("/")));
    }
}
