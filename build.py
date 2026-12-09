"""Build the installable Gephi module with a JDK and a local Gephi Toolkit 0.10.1 or 0.11.x JAR."""
import argparse
import os
import subprocess
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile

ROOT = Path(__file__).resolve().parent
MODULE = 'org.gephiplugins.clusteringna'
MODULE_FILE = MODULE.replace('.', '-')
VERSION = '1.0.0'
DEPENDENCIES = ('org.gephi.graph.api > 0.10.1', 'org.gephi.statistics.api > 0.10.1',
                'org.gephi.utils.longtask > 0.10.1')


def xml_bytes(root, dtd):
    return b'<?xml version="1.0" encoding="UTF-8"?>\n' + dtd.encode() + b'\n' + ET.tostring(root, encoding='utf-8')


def build(toolkit, java11_home, test):
    resources = ROOT / 'src/main/resources'
    sources = sorted((ROOT / 'src/main/java').rglob('*.java'))
    output = ROOT / 'dist/clustering-na.nbm'
    output.parent.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory() as temp:
        stage = Path(temp)
        classes = stage / 'classes'
        classes.mkdir()
        target = ['--release', '11'] if java11_home is None else ['-source', '11', '-target', '11', '--system', java11_home]
        subprocess.run(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', *target,
                        '-encoding', 'UTF-8', '-proc:none', '-cp', toolkit, '-d', classes, *sources], check=True)
        manifest = dict(line.split(': ', 1) for line in (ROOT / 'src/main/nbm/manifest.mf').read_text().splitlines() if line)
        manifest.update({'OpenIDE-Module': MODULE, 'OpenIDE-Module-Specification-Version': VERSION,
                         'OpenIDE-Module-Public-Packages': '-', 'OpenIDE-Module-Requires': 'org.openide.modules.ModuleFormat1',
                         'OpenIDE-Module-Module-Dependencies': ', '.join(DEPENDENCIES)})
        manifest_file = stage / 'MANIFEST.MF'
        manifest_file.write_text(''.join(f'{key}: {value}\n' for key, value in manifest.items()) + '\n')
        jar = stage / (MODULE_FILE + '.jar')
        subprocess.run(['java', '-m', 'jdk.jartool/sun.tools.jar.Main', '--create', '--file', jar,
                        '--manifest', manifest_file, '-C', classes, '.', '-C', resources, '.'], check=True)
        if test:
            test_root = ROOT / 'src/test/java'
            test_classes = stage / 'test-classes'
            test_classes.mkdir()
            compile_path = os.pathsep.join(map(str, [jar, toolkit]))
            test_sources = sorted(test_root.rglob('*.java'))
            subprocess.run(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', *target, '-encoding',
                            'UTF-8', '-proc:none', '-cp', compile_path, '-d', test_classes, *test_sources], check=True)
            run_path = os.pathsep.join(map(str, [test_classes, jar, toolkit]))
            for test_name in ['ClusteringResultTest', 'ToolkitSmokeTest']:
                subprocess.run(['java', '-ea', '--add-opens=java.base/java.net=ALL-UNNAMED',
                                '-Djava.awt.headless=true', '-cp', run_path, f'{MODULE}.{test_name}'], check=True)
        info = ET.Element('module', {'codenamebase': MODULE, 'distribution': output.name, 'downloadsize': '0',
                                     'needsrestart': 'true', 'targetcluster': 'plugins'})
        ET.SubElement(info, 'manifest', {k: v for k, v in manifest.items() if k not in {'Manifest-Version', 'OpenIDE-Module-Public-Packages'}})
        config = ET.Element('module', {'name': MODULE})
        for key, value in {'autoload': 'false', 'eager': 'false', 'enabled': 'true',
                           'jar': 'modules/' + jar.name, 'reloadable': 'false'}.items():
            ET.SubElement(config, 'param', name=key).text = value
        with ZipFile(output, 'w', ZIP_DEFLATED) as archive:
            archive.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\n\r\n')
            archive.writestr('Info/info.xml', xml_bytes(info, '<!DOCTYPE module PUBLIC "-//NetBeans//DTD Autoupdate Module Info 2.4//EN" "http://www.netbeans.org/dtds/autoupdate-info-2_4.dtd">'))
            archive.writestr(f'netbeans/config/Modules/{MODULE_FILE}.xml', xml_bytes(config, '<!DOCTYPE module PUBLIC "-//NetBeans//DTD Module Status 1.0//EN" "http://www.netbeans.org/dtds/module-status-1_0.dtd">'))
            archive.write(jar, 'netbeans/modules/' + jar.name)
    print(output)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('toolkit', type=Path, help='Path to a Gephi Toolkit all-in-one JAR')
    parser.add_argument('--java11-home', type=Path, help='Java 11 system image when the compiler has no ct.sym')
    parser.add_argument('--test', action='store_true', help='Verify graph calculations and Toolkit integration before packaging')
    args = parser.parse_args()
    build(args.toolkit.resolve(), args.java11_home, args.test)
