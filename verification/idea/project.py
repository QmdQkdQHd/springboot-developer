from pathlib import Path
from shutil import copytree
import os
import subprocess
from xml.etree import ElementTree as ET

checkout = Path.cwd() / "practice"
temp = Path(os.environ["RUNNER_TEMP"])
idea_project = temp / "Blog-API"
config = temp / "idea-config"
java = Path(os.environ["JAVA_HOME"])
package = "me.scpark.springbootdeveloper.controller"
source_dir = idea_project / "src"

copytree(checkout / "src", source_dir)
for kind, dest in (("main", "production"), ("test", "test")):
    target = idea_project / "out" / dest
    copytree(checkout / "build/classes/java" / kind, target)
    resources = checkout / "src" / kind / "resources"
    if resources.is_dir():
        copytree(resources, target, dirs_exist_ok=True)

def put(path, element):
    path.parent.mkdir(parents=True, exist_ok=True)
    ET.indent(element)
    ET.ElementTree(element).write(path, encoding="utf-8", xml_declaration=True)

def child(parent, tag, **attrs):
    return ET.SubElement(parent, tag, attrs)

project = ET.Element("project", version="4")
mods = child(child(project, "component", name="ProjectModuleManager"), "modules")
child(mods, "module", fileurl="file://$PROJECT_DIR$/practice.iml", filepath="$PROJECT_DIR$/practice.iml")
put(idea_project / ".idea/modules.xml", project)
project = ET.Element("project", version="4")
child(project, "component", name="ProjectRootManager", version="2", languageLevel="JDK_17",
      **{"project-jdk-name": "Java 17", "project-jdk-type": "JavaSDK"})
put(idea_project / ".idea/misc.xml", project)

module = ET.Element("module", type="JAVA_MODULE", version="4")
roots = child(module, "component", name="NewModuleRootManager", **{"inherit-compiler-output": "false"})
child(roots, "output", url="file://$MODULE_DIR$/out/production")
child(roots, "output-test", url="file://$MODULE_DIR$/out/test")
child(roots, "exclude-output")
content = child(roots, "content", url="file://$MODULE_DIR$")
for kind in ("main", "test"):
    child(content, "sourceFolder", url="file://$MODULE_DIR$/src/" + kind + "/java",
          isTestSource="true" if kind == "test" else "false")
child(roots, "orderEntry", type="inheritedJdk")
child(roots, "orderEntry", type="sourceFolder", forTests="false")
lib = child(child(roots, "orderEntry", type="module-library"), "library", name="Spring Boot and JUnit")
classes = child(lib, "CLASSES")
for line in (temp / "junit-libraries.txt").read_text().splitlines():
    dep = Path(line)
    child(classes, "root", url="jar://" + str(dep) + "!/")
child(lib, "JAVADOC")
child(lib, "SOURCES")
put(idea_project / "practice.iml", module)

project = ET.Element("project", version="4")
runs = child(project, "component", name="RunManager", selected="JUnit.BlogApiControllerTest")
run = child(runs, "configuration", name="BlogApiControllerTest", type="JUnit", factoryName="JUnit", default="false")
child(run, "module", name="practice")
for key, value in {"TEST_OBJECT": "class", "PACKAGE_NAME": package,
                   "MAIN_CLASS_NAME": package + ".BlogApiControllerTest",
                   "VM_PARAMETERS": "-Dfile.encoding=UTF-8"}.items():
    child(run, "option", name=key, value=value)
child(run, "method", v="2")
put(idea_project / ".idea/workspace.xml", project)

app = ET.Element("application")
sdk = child(child(app, "component", name="ProjectJdkTable"), "jdk", version="2")
for tag, value in {"name": "Java 17", "type": "JavaSDK", "version": 'java version "17"', "homePath": str(java)}.items():
    child(sdk, tag, value=value)
sdk_roots = child(sdk, "roots")
cp = child(child(sdk_roots, "classPath"), "root", type="composite")
for mod in subprocess.check_output([str(java / "bin/java"), "--list-modules"], text=True).splitlines():
    child(cp, "root", type="simple", url="jrt://" + str(java) + "!/" + mod.split("@")[0])
put(config / "options/jdk.table.xml", app)
