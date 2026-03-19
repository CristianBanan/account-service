#!/usr/bin/env groovy
/**
 * The script generates AppConstants.java from constants.properties, which is called on MVN build
 */

import java.util.Properties
import java.io.File
import java.io.FileReader

def baseDir = project.basedir
def propsFile = new File(baseDir, "src/main/resources/constants.properties")
def outputDir = new File(baseDir, "target/generated-sources/constants")
def javaFile = new File(outputDir, "com/accountservice/config/AppConstants.java")

outputDir.mkdirs()
javaFile.parentFile.mkdirs()

def props = new Properties()
props.load(new FileReader(propsFile))

def javaCode = """package com.accountservice.config;

public class AppConstants {

"""

props.each { key, value ->
    javaCode += """    public static final String ${key} = "${value}";\n"""
}

javaCode += """
    private AppConstants() {
       
    }
}
"""

javaFile.text = javaCode