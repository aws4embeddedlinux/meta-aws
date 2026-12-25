SUMMARY = "AWS IoT Greengrass Nucleus - Built from Source"
DESCRIPTION = "The Greengrass nucleus component provides functionality for device side orchestration of deployments and lifecycle management for execution of Greengrass components and applications. Built from source with custom patches."
HOMEPAGE = "https://github.com/aws-greengrass/aws-greengrass-nucleus"
LICENSE = "Apache-2.0"

CONFLICTS = "greengrass-bin"

require classes/greengrass-common.inc

# Maven repository mappings for custom Greengrass artifacts
MAVEN_REPO_URLS = "greengrass-common=https://d2jrmugq4soldf.cloudfront.net/snapshots yle-public=https://d2x444wtt5plvm.cloudfront.net/release"

# Maven dependencies are pre-downloaded and stored in greengrass-maven-deps.inc
# To update after a version upgrade, run: bitbake greengrass -c update_maven_deps
require greengrass-maven-deps.inc

# Fix repository URLs for Greengrass-specific artifacts after update_maven_deps
do_update_maven_deps[postfuncs] += "fix_greengrass_maven_repos"

python fix_greengrass_maven_repos() {
    import os
    import re
    
    thisdir = d.getVar("THISDIR")
    bpn = d.getVar("BPN")
    deps_file = os.path.join(thisdir, f"{bpn}-maven-deps.inc")
    
    if not os.path.exists(deps_file):
        return
    
    # Parse MAVEN_REPO_URLS to get repository mappings
    repo_urls = {}
    custom_repos = d.getVar("MAVEN_REPO_URLS") or ""
    for mapping in custom_repos.split():
        if "=" in mapping:
            repo_id, url = mapping.split("=", 1)
            repo_urls[repo_id] = url
    
    if not repo_urls:
        return
    
    # Read the file
    with open(deps_file, 'r') as f:
        content = f.read()
    
    # Get URLs from mappings
    greengrass_url = repo_urls.get("greengrass-common", "")
    yle_url = repo_urls.get("yle-public", "")
    
    if greengrass_url:
        # Fix Greengrass SNAPSHOT artifacts (com/aws/greengrass and -GG-SNAPSHOT)
        content = re.sub(
            r'https://repo1\.maven\.org/maven2/(com/aws/greengrass/[^"]*SNAPSHOT[^"]*)',
            f'{greengrass_url}/\\1',
            content
        )
        content = re.sub(
            r'https://repo1\.maven\.org/maven2/([^"]*-GG-SNAPSHOT[^"]*)',
            f'{greengrass_url}/\\1',
            content
        )
    
    if yle_url:
        # Fix yle-public artifacts
        content = re.sub(
            r'https://repo1\.maven\.org/maven2/(fi/yle/[^"]*)',
            f'{yle_url}/\\1',
            content
        )
    
    # Write back
    with open(deps_file, 'w') as f:
        f.write(content)
    
    bb.note("Fixed Greengrass-specific Maven repository URLs")
}

LIC_FILES_CHKSUM = "file://LICENSE;md5=34400b68072d710fecd0a2940a0d1658"

# Build dependencies
DEPENDS += "\
    gettext-native \
    python3-pyyaml-native \
    maven-native \
    jdk-11-native \
"

# enable fleetprovisioning for testing by default to get test coverage
PACKAGECONFIG ??= "${@('fleetprovisioning' if bb.utils.to_boolean(d.getVar('PTEST_ENABLED'), False) else '')}"

PACKAGECONFIG[fleetprovisioning] = ",,greengrass-plugin-fleetprovisioning,greengrass-plugin-fleetprovisioning"
PACKAGECONFIG[pkcs11] = ",,greengrass-plugin-pkcs11,greengrass-plugin-pkcs11"

SRCREV = "87159eaa6983b519bf70cd36f26aaaaf18d1c119"
SRC_URI = "git://github.com/aws-greengrass/aws-greengrass-nucleus.git;protocol=https;nobranch=1;tag=v${PV};name=greengrass;branch=release_2.19.x \
           file://002-fix-service-exec-and-docker.patch \
           file://greengrassv2-init.yaml \
           file://run-ptest \
           file://config.yaml.template \
           https://repo1.maven.org/maven2/antlr/antlr/2.7.2/antlr-2.7.2.jar;name=maven-2a532069;downloadfilename=maven-2a532069-antlr-2.7.2.jar \
           https://repo1.maven.org/maven2/antlr/antlr/2.7.2/antlr-2.7.2.pom;name=maven-5e9abd6c;downloadfilename=maven-5e9abd6c-antlr-2.7.2.pom \
           https://repo1.maven.org/maven2/antlr/antlr/2.7.7/antlr-2.7.7.jar;name=maven-88fbda4b;downloadfilename=maven-88fbda4b-antlr-2.7.7.jar \
           https://repo1.maven.org/maven2/antlr/antlr/2.7.7/antlr-2.7.7.pom;name=maven-100f793b;downloadfilename=maven-100f793b-antlr-2.7.7.pom \
           https://repo1.maven.org/maven2/aopalliance/aopalliance/1.0/aopalliance-1.0.jar;name=maven-0addec67;downloadfilename=maven-0addec67-aopalliance-1.0.jar \
           https://repo1.maven.org/maven2/aopalliance/aopalliance/1.0/aopalliance-1.0.pom;name=maven-26e82330;downloadfilename=maven-26e82330-aopalliance-1.0.pom \
           https://repo1.maven.org/maven2/asm/asm-parent/3.3.1/asm-parent-3.3.1.pom;name=maven-2c62f613;downloadfilename=maven-2c62f613-asm-parent-3.3.1.pom \
           https://repo1.maven.org/maven2/asm/asm/3.3.1/asm-3.3.1.jar;name=maven-c2b39275;downloadfilename=maven-c2b39275-asm-3.3.1.jar \
           https://repo1.maven.org/maven2/asm/asm/3.3.1/asm-3.3.1.pom;name=maven-6e9dcc03;downloadfilename=maven-6e9dcc03-asm-3.3.1.pom \
           https://repo1.maven.org/maven2/avalon-framework/avalon-framework/4.1.3/avalon-framework-4.1.3.pom;name=maven-c6c971b1;downloadfilename=maven-c6c971b1-avalon-framework-4.1.3.pom \
           https://repo1.maven.org/maven2/backport-util-concurrent/backport-util-concurrent/3.1/backport-util-concurrent-3.1.pom;name=maven-77047109;downloadfilename=maven-77047109-backport-util-concurrent-3.1.pom \
           https://repo1.maven.org/maven2/ch/qos/logback/logback-classic/1.2.3/logback-classic-1.2.3.jar;name=maven-fb53f853;downloadfilename=maven-fb53f853-logback-classic-1.2.3.jar \
           https://repo1.maven.org/maven2/ch/qos/logback/logback-classic/1.2.3/logback-classic-1.2.3.pom;name=maven-a051eb1a;downloadfilename=maven-a051eb1a-logback-classic-1.2.3.pom \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/ch/qos/logback/logback-classic/1.3.14-GG-SNAPSHOT/logback-classic-1.3.14-GG-20231222.235439-1.jar;name=maven-0df77741;downloadfilename=maven-0df77741-logback-classic-1.3.14-GG-20231222.235439-1.jar \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/ch/qos/logback/logback-classic/1.3.14-GG-SNAPSHOT/logback-classic-1.3.14-GG-20231222.235439-1.pom;name=maven-b07fea11;downloadfilename=maven-b07fea11-logback-classic-1.3.14-GG-20231222.235439-1.pom \
           https://repo1.maven.org/maven2/ch/qos/logback/logback-core/1.2.3/logback-core-1.2.3.jar;name=maven-5946d837;downloadfilename=maven-5946d837-logback-core-1.2.3.jar \
           https://repo1.maven.org/maven2/ch/qos/logback/logback-core/1.2.3/logback-core-1.2.3.pom;name=maven-df4d7181;downloadfilename=maven-df4d7181-logback-core-1.2.3.pom \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/ch/qos/logback/logback-core/1.3.14-GG-SNAPSHOT/logback-core-1.3.14-GG-20240112.194300-1.jar;name=maven-87e0a5f9;downloadfilename=maven-87e0a5f9-logback-core-1.3.14-GG-20240112.194300-1.jar \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/ch/qos/logback/logback-core/1.3.14-GG-SNAPSHOT/logback-core-1.3.14-GG-20240112.194300-1.pom;name=maven-b1eef9bc;downloadfilename=maven-b1eef9bc-logback-core-1.3.14-GG-20240112.194300-1.pom \
           https://repo1.maven.org/maven2/ch/qos/logback/logback-core/1.3.14/logback-core-1.3.14.pom;name=maven-f5f0e306;downloadfilename=maven-f5f0e306-logback-core-1.3.14.pom \
           https://repo1.maven.org/maven2/ch/qos/logback/logback-parent/1.2.3/logback-parent-1.2.3.pom;name=maven-79cd021d;downloadfilename=maven-79cd021d-logback-parent-1.2.3.pom \
           https://repo1.maven.org/maven2/ch/qos/logback/logback-parent/1.3.14/logback-parent-1.3.14.pom;name=maven-796dcc4c;downloadfilename=maven-796dcc4c-logback-parent-1.3.14.pom \
           https://repo1.maven.org/maven2/classworlds/classworlds/1.1-alpha-2/classworlds-1.1-alpha-2.jar;name=maven-2bf4e59f;downloadfilename=maven-2bf4e59f-classworlds-1.1-alpha-2.jar \
           https://repo1.maven.org/maven2/classworlds/classworlds/1.1-alpha-2/classworlds-1.1-alpha-2.pom;name=maven-0cc64796;downloadfilename=maven-0cc64796-classworlds-1.1-alpha-2.pom \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-core/1.11.495/aws-java-sdk-core-1.11.495.jar;name=maven-1b21a0e4;downloadfilename=maven-1b21a0e4-aws-java-sdk-core-1.11.495.jar \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-core/1.11.495/aws-java-sdk-core-1.11.495.pom;name=maven-e3f9185a;downloadfilename=maven-e3f9185a-aws-java-sdk-core-1.11.495.pom \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-kms/1.11.495/aws-java-sdk-kms-1.11.495.jar;name=maven-27251f12;downloadfilename=maven-27251f12-aws-java-sdk-kms-1.11.495.jar \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-kms/1.11.495/aws-java-sdk-kms-1.11.495.pom;name=maven-13b3a807;downloadfilename=maven-13b3a807-aws-java-sdk-kms-1.11.495.pom \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-pom/1.11.495/aws-java-sdk-pom-1.11.495.pom;name=maven-cb94fdc7;downloadfilename=maven-cb94fdc7-aws-java-sdk-pom-1.11.495.pom \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-s3/1.11.495/aws-java-sdk-s3-1.11.495.jar;name=maven-5d00bea5;downloadfilename=maven-5d00bea5-aws-java-sdk-s3-1.11.495.jar \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-s3/1.11.495/aws-java-sdk-s3-1.11.495.pom;name=maven-b7a5f05a;downloadfilename=maven-b7a5f05a-aws-java-sdk-s3-1.11.495.pom \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-sts/1.11.495/aws-java-sdk-sts-1.11.495.jar;name=maven-6633e088;downloadfilename=maven-6633e088-aws-java-sdk-sts-1.11.495.jar \
           https://repo1.maven.org/maven2/com/amazonaws/aws-java-sdk-sts/1.11.495/aws-java-sdk-sts-1.11.495.pom;name=maven-9b8b1978;downloadfilename=maven-9b8b1978-aws-java-sdk-sts-1.11.495.pom \
           https://repo1.maven.org/maven2/com/amazonaws/jmespath-java/1.11.495/jmespath-java-1.11.495.jar;name=maven-9d4035d5;downloadfilename=maven-9d4035d5-jmespath-java-1.11.495.jar \
           https://repo1.maven.org/maven2/com/amazonaws/jmespath-java/1.11.495/jmespath-java-1.11.495.pom;name=maven-535f2eb3;downloadfilename=maven-535f2eb3-jmespath-java-1.11.495.pom \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/com/aws/greengrass/component-common/2.1.1-SNAPSHOT/component-common-2.1.1-20240722.172146-16.jar;name=maven-cf3dcfb5;downloadfilename=maven-cf3dcfb5-component-common-2.1.1-20240722.172146-16.jar \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/com/aws/greengrass/component-common/2.1.1-SNAPSHOT/component-common-2.1.1-20240722.172146-16.pom;name=maven-ad5811cf;downloadfilename=maven-ad5811cf-component-common-2.1.1-20240722.172146-16.pom \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/com/aws/greengrass/logging/2.4.0-SNAPSHOT/logging-2.4.0-20260414.172556-1.jar;name=maven-78b3d06f;downloadfilename=maven-78b3d06f-logging-2.4.0-20260414.172556-1.jar \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/com/aws/greengrass/logging/2.4.0-SNAPSHOT/logging-2.4.0-20260414.172556-1.pom;name=maven-a9f7dd60;downloadfilename=maven-a9f7dd60-logging-2.4.0-20260414.172556-1.pom \
           https://repo1.maven.org/maven2/com/beust/jcommander/1.72/jcommander-1.72.jar;name=maven-e0de160b;downloadfilename=maven-e0de160b-jcommander-1.72.jar \
           https://repo1.maven.org/maven2/com/beust/jcommander/1.72/jcommander-1.72.pom;name=maven-c23f7e6b;downloadfilename=maven-c23f7e6b-jcommander-1.72.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.15.2/jackson-annotations-2.15.2.pom;name=maven-cdf7c1ba;downloadfilename=maven-cdf7c1ba-jackson-annotations-2.15.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.16.0/jackson-annotations-2.16.0.jar;name=maven-c4b90ea0;downloadfilename=maven-c4b90ea0-jackson-annotations-2.16.0.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.16.0/jackson-annotations-2.16.0.pom;name=maven-23dfe105;downloadfilename=maven-23dfe105-jackson-annotations-2.16.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.6.0/jackson-annotations-2.6.0.jar;name=maven-03348c04;downloadfilename=maven-03348c04-jackson-annotations-2.6.0.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.6.0/jackson-annotations-2.6.0.pom;name=maven-2bb8f72f;downloadfilename=maven-2bb8f72f-jackson-annotations-2.6.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.15.2/jackson-core-2.15.2.pom;name=maven-91e3cad5;downloadfilename=maven-91e3cad5-jackson-core-2.15.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.16.0/jackson-core-2.16.0.jar;name=maven-66e2cde4;downloadfilename=maven-66e2cde4-jackson-core-2.16.0.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.16.0/jackson-core-2.16.0.pom;name=maven-95ba68ba;downloadfilename=maven-95ba68ba-jackson-core-2.16.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.6.7/jackson-core-2.6.7.jar;name=maven-918c04b9;downloadfilename=maven-918c04b9-jackson-core-2.6.7.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.6.7/jackson-core-2.6.7.pom;name=maven-c3beda70;downloadfilename=maven-c3beda70-jackson-core-2.6.7.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.15.2/jackson-databind-2.15.2.pom;name=maven-9863596d;downloadfilename=maven-9863596d-jackson-databind-2.15.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.16.0/jackson-databind-2.16.0.jar;name=maven-8aaf1753;downloadfilename=maven-8aaf1753-jackson-databind-2.16.0.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.16.0/jackson-databind-2.16.0.pom;name=maven-328bf55f;downloadfilename=maven-328bf55f-jackson-databind-2.16.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.6.7.2/jackson-databind-2.6.7.2.jar;name=maven-73d33ea4;downloadfilename=maven-73d33ea4-jackson-databind-2.6.7.2.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.6.7.2/jackson-databind-2.6.7.2.pom;name=maven-2e2fa927;downloadfilename=maven-2e2fa927-jackson-databind-2.6.7.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/dataformat/jackson-dataformat-cbor/2.6.7/jackson-dataformat-cbor-2.6.7.jar;name=maven-956a0fb9;downloadfilename=maven-956a0fb9-jackson-dataformat-cbor-2.6.7.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/dataformat/jackson-dataformat-cbor/2.6.7/jackson-dataformat-cbor-2.6.7.pom;name=maven-43909898;downloadfilename=maven-43909898-jackson-dataformat-cbor-2.6.7.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/dataformat/jackson-dataformat-yaml/2.15.2/jackson-dataformat-yaml-2.15.2.pom;name=maven-16d8ab85;downloadfilename=maven-16d8ab85-jackson-dataformat-yaml-2.15.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/dataformat/jackson-dataformat-yaml/2.16.0/jackson-dataformat-yaml-2.16.0.jar;name=maven-7d0a5022;downloadfilename=maven-7d0a5022-jackson-dataformat-yaml-2.16.0.jar \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/dataformat/jackson-dataformat-yaml/2.16.0/jackson-dataformat-yaml-2.16.0.pom;name=maven-a25bdfb5;downloadfilename=maven-a25bdfb5-jackson-dataformat-yaml-2.16.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/dataformat/jackson-dataformats-text/2.15.2/jackson-dataformats-text-2.15.2.pom;name=maven-00f8f4fb;downloadfilename=maven-00f8f4fb-jackson-dataformats-text-2.15.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/dataformat/jackson-dataformats-text/2.16.0/jackson-dataformats-text-2.16.0.pom;name=maven-55415330;downloadfilename=maven-55415330-jackson-dataformats-text-2.16.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-base/2.15.2/jackson-base-2.15.2.pom;name=maven-811ffa1b;downloadfilename=maven-811ffa1b-jackson-base-2.15.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-base/2.16.0/jackson-base-2.16.0.pom;name=maven-f9b7476e;downloadfilename=maven-f9b7476e-jackson-base-2.16.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-bom/2.15.2/jackson-bom-2.15.2.pom;name=maven-1ead6302;downloadfilename=maven-1ead6302-jackson-bom-2.15.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-bom/2.16.0/jackson-bom-2.16.0.pom;name=maven-5aaa2887;downloadfilename=maven-5aaa2887-jackson-bom-2.16.0.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-parent/2.15/jackson-parent-2.15.pom;name=maven-6cdf97bc;downloadfilename=maven-6cdf97bc-jackson-parent-2.15.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-parent/2.16/jackson-parent-2.16.pom;name=maven-8bf61428;downloadfilename=maven-8bf61428-jackson-parent-2.16.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-parent/2.6.1/jackson-parent-2.6.1.pom;name=maven-b4e97a2a;downloadfilename=maven-b4e97a2a-jackson-parent-2.6.1.pom \
           https://repo1.maven.org/maven2/com/fasterxml/jackson/jackson-parent/2.6.2/jackson-parent-2.6.2.pom;name=maven-433ab05c;downloadfilename=maven-433ab05c-jackson-parent-2.6.2.pom \
           https://repo1.maven.org/maven2/com/fasterxml/oss-parent/23/oss-parent-23.pom;name=maven-4c3ac4f7;downloadfilename=maven-4c3ac4f7-oss-parent-23.pom \
           https://repo1.maven.org/maven2/com/fasterxml/oss-parent/24/oss-parent-24.pom;name=maven-e3809d58;downloadfilename=maven-e3809d58-oss-parent-24.pom \
           https://repo1.maven.org/maven2/com/fasterxml/oss-parent/50/oss-parent-50.pom;name=maven-f5da55dd;downloadfilename=maven-f5da55dd-oss-parent-50.pom \
           https://repo1.maven.org/maven2/com/fasterxml/oss-parent/56/oss-parent-56.pom;name=maven-fd491f78;downloadfilename=maven-fd491f78-oss-parent-56.pom \
           https://repo1.maven.org/maven2/com/github/grantwest/eventually/hamcrest-eventually-matchers/0.0.3/hamcrest-eventually-matchers-0.0.3.jar;name=maven-0efa43bc;downloadfilename=maven-0efa43bc-hamcrest-eventually-matchers-0.0.3.jar \
           https://repo1.maven.org/maven2/com/github/grantwest/eventually/hamcrest-eventually-matchers/0.0.3/hamcrest-eventually-matchers-0.0.3.pom;name=maven-cfa5689e;downloadfilename=maven-cfa5689e-hamcrest-eventually-matchers-0.0.3.pom \
           https://repo1.maven.org/maven2/com/github/hazendaz/base-parent/24/base-parent-24.pom;name=maven-a20c4214;downloadfilename=maven-a20c4214-base-parent-24.pom \
           https://repo1.maven.org/maven2/com/github/javaparser/javaparser-core/3.15.13/javaparser-core-3.15.13.jar;name=maven-0a14db19;downloadfilename=maven-0a14db19-javaparser-core-3.15.13.jar \
           https://repo1.maven.org/maven2/com/github/javaparser/javaparser-core/3.15.13/javaparser-core-3.15.13.pom;name=maven-caefdda8;downloadfilename=maven-caefdda8-javaparser-core-3.15.13.pom \
           https://repo1.maven.org/maven2/com/github/javaparser/javaparser-parent/3.15.13/javaparser-parent-3.15.13.pom;name=maven-d159bd70;downloadfilename=maven-d159bd70-javaparser-parent-3.15.13.pom \
           https://repo1.maven.org/maven2/com/github/luben/zstd-jni/1.5.5-2/zstd-jni-1.5.5-2.jar;name=maven-284c0c8b;downloadfilename=maven-284c0c8b-zstd-jni-1.5.5-2.jar \
           https://repo1.maven.org/maven2/com/github/luben/zstd-jni/1.5.5-2/zstd-jni-1.5.5-2.pom;name=maven-7fd0cde8;downloadfilename=maven-7fd0cde8-zstd-jni-1.5.5-2.pom \
           https://repo1.maven.org/maven2/com/github/oshi/oshi-core/6.4.4/oshi-core-6.4.4.jar;name=maven-423ef4cd;downloadfilename=maven-423ef4cd-oshi-core-6.4.4.jar \
           https://repo1.maven.org/maven2/com/github/oshi/oshi-core/6.4.4/oshi-core-6.4.4.pom;name=maven-2d03f487;downloadfilename=maven-2d03f487-oshi-core-6.4.4.pom \
           https://repo1.maven.org/maven2/com/github/oshi/oshi-parent/6.4.4/oshi-parent-6.4.4.pom;name=maven-8cdbbbcf;downloadfilename=maven-8cdbbbcf-oshi-parent-6.4.4.pom \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs-annotations/4.0.0/spotbugs-annotations-4.0.0.jar;name=maven-3adeaad9;downloadfilename=maven-3adeaad9-spotbugs-annotations-4.0.0.jar \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs-annotations/4.0.0/spotbugs-annotations-4.0.0.pom;name=maven-5a6ed18a;downloadfilename=maven-5a6ed18a-spotbugs-annotations-4.0.0.pom \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs-annotations/4.6.0/spotbugs-annotations-4.6.0.jar;name=maven-b7021b4e;downloadfilename=maven-b7021b4e-spotbugs-annotations-4.6.0.jar \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs-annotations/4.6.0/spotbugs-annotations-4.6.0.pom;name=maven-3fcfe90a;downloadfilename=maven-3fcfe90a-spotbugs-annotations-4.6.0.pom \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs-annotations/4.7.3/spotbugs-annotations-4.7.3.pom;name=maven-369010a1;downloadfilename=maven-369010a1-spotbugs-annotations-4.7.3.pom \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs-maven-plugin/4.0.0/spotbugs-maven-plugin-4.0.0.jar;name=maven-79e49f00;downloadfilename=maven-79e49f00-spotbugs-maven-plugin-4.0.0.jar \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs-maven-plugin/4.0.0/spotbugs-maven-plugin-4.0.0.pom;name=maven-816ecc49;downloadfilename=maven-816ecc49-spotbugs-maven-plugin-4.0.0.pom \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs/4.0.0/spotbugs-4.0.0.jar;name=maven-69e67b48;downloadfilename=maven-69e67b48-spotbugs-4.0.0.jar \
           https://repo1.maven.org/maven2/com/github/spotbugs/spotbugs/4.0.0/spotbugs-4.0.0.pom;name=maven-9d9137d2;downloadfilename=maven-9d9137d2-spotbugs-4.0.0.pom \
           https://repo1.maven.org/maven2/com/google/code/findbugs/jsr305/1.3.9/jsr305-1.3.9.jar;name=maven-905721a0;downloadfilename=maven-905721a0-jsr305-1.3.9.jar \
           https://repo1.maven.org/maven2/com/google/code/findbugs/jsr305/1.3.9/jsr305-1.3.9.pom;name=maven-feab9191;downloadfilename=maven-feab9191-jsr305-1.3.9.pom \
           https://repo1.maven.org/maven2/com/google/code/findbugs/jsr305/2.0.1/jsr305-2.0.1.jar;name=maven-1e7f53fa;downloadfilename=maven-1e7f53fa-jsr305-2.0.1.jar \
           https://repo1.maven.org/maven2/com/google/code/findbugs/jsr305/2.0.1/jsr305-2.0.1.pom;name=maven-02c12c3c;downloadfilename=maven-02c12c3c-jsr305-2.0.1.pom \
           https://repo1.maven.org/maven2/com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2.jar;name=maven-766ad2a0;downloadfilename=maven-766ad2a0-jsr305-3.0.2.jar \
           https://repo1.maven.org/maven2/com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2.pom;name=maven-19889dbd;downloadfilename=maven-19889dbd-jsr305-3.0.2.pom \
           https://repo1.maven.org/maven2/com/google/code/google-collections/google-collect/snapshot-20080530/google-collect-snapshot-20080530.jar;name=maven-8cc1f081;downloadfilename=maven-8cc1f081-google-collect-snapshot-20080530.jar \
           https://repo1.maven.org/maven2/com/google/code/google-collections/google-collect/snapshot-20080530/google-collect-snapshot-20080530.pom;name=maven-7d131d6a;downloadfilename=maven-7d131d6a-google-collect-snapshot-20080530.pom \
           https://repo1.maven.org/maven2/com/google/code/gson/gson-parent/2.8.5/gson-parent-2.8.5.pom;name=maven-8f1fec72;downloadfilename=maven-8f1fec72-gson-parent-2.8.5.pom \
           https://repo1.maven.org/maven2/com/google/code/gson/gson-parent/2.9.0/gson-parent-2.9.0.pom;name=maven-af781c9a;downloadfilename=maven-af781c9a-gson-parent-2.9.0.pom \
           https://repo1.maven.org/maven2/com/google/code/gson/gson/2.8.5/gson-2.8.5.jar;name=maven-233a0149;downloadfilename=maven-233a0149-gson-2.8.5.jar \
           https://repo1.maven.org/maven2/com/google/code/gson/gson/2.8.5/gson-2.8.5.pom;name=maven-b8308557;downloadfilename=maven-b8308557-gson-2.8.5.pom \
           https://repo1.maven.org/maven2/com/google/code/gson/gson/2.9.0/gson-2.9.0.jar;name=maven-c96d6055;downloadfilename=maven-c96d6055-gson-2.9.0.jar \
           https://repo1.maven.org/maven2/com/google/code/gson/gson/2.9.0/gson-2.9.0.pom;name=maven-7190d0b0;downloadfilename=maven-7190d0b0-gson-2.9.0.pom \
           https://repo1.maven.org/maven2/com/google/collections/google-collections/1.0/google-collections-1.0.pom;name=maven-893d56af;downloadfilename=maven-893d56af-google-collections-1.0.pom \
           https://repo1.maven.org/maven2/com/google/errorprone/error_prone_annotations/2.3.4/error_prone_annotations-2.3.4.jar;name=maven-baf7d6ea;downloadfilename=maven-baf7d6ea-error_prone_annotations-2.3.4.jar \
           https://repo1.maven.org/maven2/com/google/errorprone/error_prone_annotations/2.3.4/error_prone_annotations-2.3.4.pom;name=maven-1326738a;downloadfilename=maven-1326738a-error_prone_annotations-2.3.4.pom \
           https://repo1.maven.org/maven2/com/google/errorprone/error_prone_parent/2.3.4/error_prone_parent-2.3.4.pom;name=maven-40495b43;downloadfilename=maven-40495b43-error_prone_parent-2.3.4.pom \
           https://repo1.maven.org/maven2/com/google/google/1/google-1.pom;name=maven-cd6db17a;downloadfilename=maven-cd6db17a-google-1.pom \
           https://repo1.maven.org/maven2/com/google/guava/failureaccess/1.0.1/failureaccess-1.0.1.jar;name=maven-a171ee4c;downloadfilename=maven-a171ee4c-failureaccess-1.0.1.jar \
           https://repo1.maven.org/maven2/com/google/guava/failureaccess/1.0.1/failureaccess-1.0.1.pom;name=maven-e96042ce;downloadfilename=maven-e96042ce-failureaccess-1.0.1.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava-parent/10.0.1/guava-parent-10.0.1.pom;name=maven-a3a4ec4c;downloadfilename=maven-a3a4ec4c-guava-parent-10.0.1.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava-parent/16.0.1/guava-parent-16.0.1.pom;name=maven-2c98892c;downloadfilename=maven-2c98892c-guava-parent-16.0.1.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava-parent/19.0/guava-parent-19.0.pom;name=maven-3b76ff43;downloadfilename=maven-3b76ff43-guava-parent-19.0.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava-parent/26.0-android/guava-parent-26.0-android.pom;name=maven-f8698ab4;downloadfilename=maven-f8698ab4-guava-parent-26.0-android.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava-parent/28.2-jre/guava-parent-28.2-jre.pom;name=maven-504a6d18;downloadfilename=maven-504a6d18-guava-parent-28.2-jre.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava/10.0.1/guava-10.0.1.jar;name=maven-7d228a16;downloadfilename=maven-7d228a16-guava-10.0.1.jar \
           https://repo1.maven.org/maven2/com/google/guava/guava/10.0.1/guava-10.0.1.pom;name=maven-66004371;downloadfilename=maven-66004371-guava-10.0.1.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava/16.0.1/guava-16.0.1.jar;name=maven-a896857d;downloadfilename=maven-a896857d-guava-16.0.1.jar \
           https://repo1.maven.org/maven2/com/google/guava/guava/16.0.1/guava-16.0.1.pom;name=maven-c6765758;downloadfilename=maven-c6765758-guava-16.0.1.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava/19.0/guava-19.0.jar;name=maven-58d4cc2e;downloadfilename=maven-58d4cc2e-guava-19.0.jar \
           https://repo1.maven.org/maven2/com/google/guava/guava/19.0/guava-19.0.pom;name=maven-addc064d;downloadfilename=maven-addc064d-guava-19.0.pom \
           https://repo1.maven.org/maven2/com/google/guava/guava/28.2-jre/guava-28.2-jre.jar;name=maven-fc3aa363;downloadfilename=maven-fc3aa363-guava-28.2-jre.jar \
           https://repo1.maven.org/maven2/com/google/guava/guava/28.2-jre/guava-28.2-jre.pom;name=maven-c0805261;downloadfilename=maven-c0805261-guava-28.2-jre.pom \
           https://repo1.maven.org/maven2/com/google/guava/listenablefuture/9999.0-empty-to-avoid-conflict-with-guava/listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar;name=maven-b372a037;downloadfilename=maven-b372a037-listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar \
           https://repo1.maven.org/maven2/com/google/guava/listenablefuture/9999.0-empty-to-avoid-conflict-with-guava/listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.pom;name=maven-18d4b1db;downloadfilename=maven-18d4b1db-listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.pom \
           https://repo1.maven.org/maven2/com/google/j2objc/j2objc-annotations/1.3/j2objc-annotations-1.3.jar;name=maven-21af30c9;downloadfilename=maven-21af30c9-j2objc-annotations-1.3.jar \
           https://repo1.maven.org/maven2/com/google/j2objc/j2objc-annotations/1.3/j2objc-annotations-1.3.pom;name=maven-5faca824;downloadfilename=maven-5faca824-j2objc-annotations-1.3.pom \
           https://repo1.maven.org/maven2/com/ibm/icu/icu4j/63.1/icu4j-63.1.jar;name=maven-0940c61d;downloadfilename=maven-0940c61d-icu4j-63.1.jar \
           https://repo1.maven.org/maven2/com/ibm/icu/icu4j/63.1/icu4j-63.1.pom;name=maven-5658c7bf;downloadfilename=maven-5658c7bf-icu4j-63.1.pom \
           https://repo1.maven.org/maven2/com/mycila/license-maven-plugin-parent/4.0.rc2/license-maven-plugin-parent-4.0.rc2.pom;name=maven-20583a3c;downloadfilename=maven-20583a3c-license-maven-plugin-parent-4.0.rc2.pom \
           https://repo1.maven.org/maven2/com/mycila/license-maven-plugin/4.0.rc2/license-maven-plugin-4.0.rc2.jar;name=maven-df14a873;downloadfilename=maven-df14a873-license-maven-plugin-4.0.rc2.jar \
           https://repo1.maven.org/maven2/com/mycila/license-maven-plugin/4.0.rc2/license-maven-plugin-4.0.rc2.pom;name=maven-411ea586;downloadfilename=maven-411ea586-license-maven-plugin-4.0.rc2.pom \
           https://repo1.maven.org/maven2/com/mycila/mycila-pom/3/mycila-pom-3.pom;name=maven-40277a3b;downloadfilename=maven-40277a3b-mycila-pom-3.pom \
           https://repo1.maven.org/maven2/com/mycila/mycila-xmltool/4.4.ga/mycila-xmltool-4.4.ga.jar;name=maven-75d7b2be;downloadfilename=maven-75d7b2be-mycila-xmltool-4.4.ga.jar \
           https://repo1.maven.org/maven2/com/mycila/mycila-xmltool/4.4.ga/mycila-xmltool-4.4.ga.pom;name=maven-c0c69e7b;downloadfilename=maven-c0c69e7b-mycila-xmltool-4.4.ga.pom \
           https://repo1.maven.org/maven2/com/puppycrawl/tools/checkstyle/8.29/checkstyle-8.29.jar;name=maven-94588bf4;downloadfilename=maven-94588bf4-checkstyle-8.29.jar \
           https://repo1.maven.org/maven2/com/puppycrawl/tools/checkstyle/8.29/checkstyle-8.29.pom;name=maven-7988ae30;downloadfilename=maven-7988ae30-checkstyle-8.29.pom \
           https://repo1.maven.org/maven2/com/sun/xml/bind/jaxb-bom-ext/2.2.11/jaxb-bom-ext-2.2.11.pom;name=maven-b25e0693;downloadfilename=maven-b25e0693-jaxb-bom-ext-2.2.11.pom \
           https://repo1.maven.org/maven2/com/sun/xml/bind/jaxb-core/2.2.11/jaxb-core-2.2.11.jar;name=maven-b13da0c6;downloadfilename=maven-b13da0c6-jaxb-core-2.2.11.jar \
           https://repo1.maven.org/maven2/com/sun/xml/bind/jaxb-core/2.2.11/jaxb-core-2.2.11.pom;name=maven-bf077862;downloadfilename=maven-bf077862-jaxb-core-2.2.11.pom \
           https://repo1.maven.org/maven2/com/sun/xml/bind/jaxb-impl/2.2.11/jaxb-impl-2.2.11.jar;name=maven-f91793a9;downloadfilename=maven-f91793a9-jaxb-impl-2.2.11.jar \
           https://repo1.maven.org/maven2/com/sun/xml/bind/jaxb-impl/2.2.11/jaxb-impl-2.2.11.pom;name=maven-0ccedce4;downloadfilename=maven-0ccedce4-jaxb-impl-2.2.11.pom \
           https://repo1.maven.org/maven2/com/sun/xml/bind/mvn/jaxb-bundles/2.2.11/jaxb-bundles-2.2.11.pom;name=maven-f60261b1;downloadfilename=maven-f60261b1-jaxb-bundles-2.2.11.pom \
           https://repo1.maven.org/maven2/com/sun/xml/bind/mvn/jaxb-parent/2.2.11/jaxb-parent-2.2.11.pom;name=maven-b5301b71;downloadfilename=maven-b5301b71-jaxb-parent-2.2.11.pom \
           https://repo1.maven.org/maven2/com/thoughtworks/qdox/qdox/1.12.1/qdox-1.12.1.jar;name=maven-21fba22f;downloadfilename=maven-21fba22f-qdox-1.12.1.jar \
           https://repo1.maven.org/maven2/com/thoughtworks/qdox/qdox/1.12.1/qdox-1.12.1.pom;name=maven-c52a6616;downloadfilename=maven-c52a6616-qdox-1.12.1.pom \
           https://repo1.maven.org/maven2/com/thoughtworks/qdox/qdox/2.0-M9/qdox-2.0-M9.jar;name=maven-ee2f7fa6;downloadfilename=maven-ee2f7fa6-qdox-2.0-M9.jar \
           https://repo1.maven.org/maven2/com/thoughtworks/qdox/qdox/2.0-M9/qdox-2.0-M9.pom;name=maven-8fb39a1e;downloadfilename=maven-8fb39a1e-qdox-2.0-M9.pom \
           https://repo1.maven.org/maven2/com/thoughtworks/qdox/qdox/2.0.1/qdox-2.0.1.jar;name=maven-c28db460;downloadfilename=maven-c28db460-qdox-2.0.1.jar \
           https://repo1.maven.org/maven2/com/thoughtworks/qdox/qdox/2.0.1/qdox-2.0.1.pom;name=maven-c605716f;downloadfilename=maven-c605716f-qdox-2.0.1.pom \
           https://repo1.maven.org/maven2/com/vdurmont/semver4j/3.1.0/semver4j-3.1.0.jar;name=maven-0f33724d;downloadfilename=maven-0f33724d-semver4j-3.1.0.jar \
           https://repo1.maven.org/maven2/com/vdurmont/semver4j/3.1.0/semver4j-3.1.0.pom;name=maven-45b78699;downloadfilename=maven-45b78699-semver4j-3.1.0.pom \
           https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.6/commons-beanutils-1.6.pom;name=maven-f1309fdb;downloadfilename=maven-f1309fdb-commons-beanutils-1.6.pom \
           https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.7.0/commons-beanutils-1.7.0.jar;name=maven-24bcaa20;downloadfilename=maven-24bcaa20-commons-beanutils-1.7.0.jar \
           https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.7.0/commons-beanutils-1.7.0.pom;name=maven-b6aca646;downloadfilename=maven-b6aca646-commons-beanutils-1.7.0.pom \
           https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.8.3/commons-beanutils-1.8.3.pom;name=maven-552ad568;downloadfilename=maven-552ad568-commons-beanutils-1.8.3.pom \
           https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.9.2/commons-beanutils-1.9.2.pom;name=maven-ad1ca036;downloadfilename=maven-ad1ca036-commons-beanutils-1.9.2.pom \
           https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.9.4/commons-beanutils-1.9.4.jar;name=maven-7d938c81;downloadfilename=maven-7d938c81-commons-beanutils-1.9.4.jar \
           https://repo1.maven.org/maven2/commons-beanutils/commons-beanutils/1.9.4/commons-beanutils-1.9.4.pom;name=maven-c35cca7b;downloadfilename=maven-c35cca7b-commons-beanutils-1.9.4.pom \
           https://repo1.maven.org/maven2/commons-chain/commons-chain/1.1/commons-chain-1.1.jar;name=maven-e408f72d;downloadfilename=maven-e408f72d-commons-chain-1.1.jar \
           https://repo1.maven.org/maven2/commons-chain/commons-chain/1.1/commons-chain-1.1.pom;name=maven-cf0c15c4;downloadfilename=maven-cf0c15c4-commons-chain-1.1.pom \
           https://repo1.maven.org/maven2/commons-chain/commons-chain/1.2/commons-chain-1.2.jar;name=maven-d5489b5f;downloadfilename=maven-d5489b5f-commons-chain-1.2.jar \
           https://repo1.maven.org/maven2/commons-chain/commons-chain/1.2/commons-chain-1.2.pom;name=maven-c46af70f;downloadfilename=maven-c46af70f-commons-chain-1.2.pom \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.10/commons-codec-1.10.jar;name=maven-4241dfa9;downloadfilename=maven-4241dfa9-commons-codec-1.10.jar \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.10/commons-codec-1.10.pom;name=maven-bdb8db70;downloadfilename=maven-bdb8db70-commons-codec-1.10.pom \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.11/commons-codec-1.11.jar;name=maven-e599d531;downloadfilename=maven-e599d531-commons-codec-1.11.jar \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.11/commons-codec-1.11.pom;name=maven-c1e7140d;downloadfilename=maven-c1e7140d-commons-codec-1.11.pom \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.14/commons-codec-1.14.jar;name=maven-a128e4f9;downloadfilename=maven-a128e4f9-commons-codec-1.14.jar \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.14/commons-codec-1.14.pom;name=maven-968560c2;downloadfilename=maven-968560c2-commons-codec-1.14.pom \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.17.1/commons-codec-1.17.1.jar;name=maven-f9f6cb10;downloadfilename=maven-f9f6cb10-commons-codec-1.17.1.jar \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.17.1/commons-codec-1.17.1.pom;name=maven-7fa0db4d;downloadfilename=maven-7fa0db4d-commons-codec-1.17.1.pom \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.2/commons-codec-1.2.jar;name=maven-9898a3b3;downloadfilename=maven-9898a3b3-commons-codec-1.2.jar \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.2/commons-codec-1.2.pom;name=maven-28d6c089;downloadfilename=maven-28d6c089-commons-codec-1.2.pom \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.3/commons-codec-1.3.jar;name=maven-1bafd2ec;downloadfilename=maven-1bafd2ec-commons-codec-1.3.jar \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.3/commons-codec-1.3.pom;name=maven-d157e342;downloadfilename=maven-d157e342-commons-codec-1.3.pom \
           https://repo1.maven.org/maven2/commons-codec/commons-codec/1.9/commons-codec-1.9.pom;name=maven-e5efcf03;downloadfilename=maven-e5efcf03-commons-codec-1.9.pom \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/2.0/commons-collections-2.0.pom;name=maven-dafa5cd1;downloadfilename=maven-dafa5cd1-commons-collections-2.0.pom \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/2.1/commons-collections-2.1.pom;name=maven-f8a93d50;downloadfilename=maven-f8a93d50-commons-collections-2.1.pom \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/3.1/commons-collections-3.1.pom;name=maven-59c9e5fc;downloadfilename=maven-59c9e5fc-commons-collections-3.1.pom \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/3.2.1/commons-collections-3.2.1.jar;name=maven-87363a4c;downloadfilename=maven-87363a4c-commons-collections-3.2.1.jar \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/3.2.1/commons-collections-3.2.1.pom;name=maven-1f9626cb;downloadfilename=maven-1f9626cb-commons-collections-3.2.1.pom \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/3.2.2/commons-collections-3.2.2.jar;name=maven-eeeae917;downloadfilename=maven-eeeae917-commons-collections-3.2.2.jar \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/3.2.2/commons-collections-3.2.2.pom;name=maven-d5d81fcc;downloadfilename=maven-d5d81fcc-commons-collections-3.2.2.pom \
           https://repo1.maven.org/maven2/commons-collections/commons-collections/3.2/commons-collections-3.2.pom;name=maven-6da6d5e6;downloadfilename=maven-6da6d5e6-commons-collections-3.2.pom \
           https://repo1.maven.org/maven2/commons-digester/commons-digester/1.6/commons-digester-1.6.jar;name=maven-4040c63d;downloadfilename=maven-4040c63d-commons-digester-1.6.jar \
           https://repo1.maven.org/maven2/commons-digester/commons-digester/1.6/commons-digester-1.6.pom;name=maven-9ef0db04;downloadfilename=maven-9ef0db04-commons-digester-1.6.pom \
           https://repo1.maven.org/maven2/commons-digester/commons-digester/1.8.1/commons-digester-1.8.1.pom;name=maven-99f819f4;downloadfilename=maven-99f819f4-commons-digester-1.8.1.pom \
           https://repo1.maven.org/maven2/commons-digester/commons-digester/1.8/commons-digester-1.8.jar;name=maven-05662373;downloadfilename=maven-05662373-commons-digester-1.8.jar \
           https://repo1.maven.org/maven2/commons-digester/commons-digester/1.8/commons-digester-1.8.pom;name=maven-c10144f2;downloadfilename=maven-c10144f2-commons-digester-1.8.pom \
           https://repo1.maven.org/maven2/commons-digester/commons-digester/2.1/commons-digester-2.1.jar;name=maven-e0b2b980;downloadfilename=maven-e0b2b980-commons-digester-2.1.jar \
           https://repo1.maven.org/maven2/commons-digester/commons-digester/2.1/commons-digester-2.1.pom;name=maven-15a59c0e;downloadfilename=maven-15a59c0e-commons-digester-2.1.pom \
           https://repo1.maven.org/maven2/commons-httpclient/commons-httpclient/3.1/commons-httpclient-3.1.jar;name=maven-dbd4953d;downloadfilename=maven-dbd4953d-commons-httpclient-3.1.jar \
           https://repo1.maven.org/maven2/commons-httpclient/commons-httpclient/3.1/commons-httpclient-3.1.pom;name=maven-8a9b07d4;downloadfilename=maven-8a9b07d4-commons-httpclient-3.1.pom \
           https://repo1.maven.org/maven2/commons-io/commons-io/1.4/commons-io-1.4.jar;name=maven-a7f71359;downloadfilename=maven-a7f71359-commons-io-1.4.jar \
           https://repo1.maven.org/maven2/commons-io/commons-io/1.4/commons-io-1.4.pom;name=maven-2dae496a;downloadfilename=maven-2dae496a-commons-io-1.4.pom \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.11.0/commons-io-2.11.0.jar;name=maven-961b2f6d;downloadfilename=maven-961b2f6d-commons-io-2.11.0.jar \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.11.0/commons-io-2.11.0.pom;name=maven-2e016fd7;downloadfilename=maven-2e016fd7-commons-io-2.11.0.pom \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.4/commons-io-2.4.jar;name=maven-cc6a41dc;downloadfilename=maven-cc6a41dc-commons-io-2.4.jar \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.4/commons-io-2.4.pom;name=maven-b2b5dd46;downloadfilename=maven-b2b5dd46-commons-io-2.4.pom \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.5/commons-io-2.5.jar;name=maven-a1041834;downloadfilename=maven-a1041834-commons-io-2.5.jar \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.5/commons-io-2.5.pom;name=maven-28ebb299;downloadfilename=maven-28ebb299-commons-io-2.5.pom \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.6/commons-io-2.6.jar;name=maven-f877d304;downloadfilename=maven-f877d304-commons-io-2.6.jar \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.6/commons-io-2.6.pom;name=maven-0c238638;downloadfilename=maven-0c238638-commons-io-2.6.pom \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.7/commons-io-2.7.jar;name=maven-4547858f;downloadfilename=maven-4547858f-commons-io-2.7.jar \
           https://repo1.maven.org/maven2/commons-io/commons-io/2.7/commons-io-2.7.pom;name=maven-6d5e5bf1;downloadfilename=maven-6d5e5bf1-commons-io-2.7.pom \
           https://repo1.maven.org/maven2/commons-lang/commons-lang/2.1/commons-lang-2.1.jar;name=maven-2ded7343;downloadfilename=maven-2ded7343-commons-lang-2.1.jar \
           https://repo1.maven.org/maven2/commons-lang/commons-lang/2.1/commons-lang-2.1.pom;name=maven-f1a709cd;downloadfilename=maven-f1a709cd-commons-lang-2.1.pom \
           https://repo1.maven.org/maven2/commons-lang/commons-lang/2.4/commons-lang-2.4.jar;name=maven-2c73b940;downloadfilename=maven-2c73b940-commons-lang-2.4.jar \
           https://repo1.maven.org/maven2/commons-lang/commons-lang/2.4/commons-lang-2.4.pom;name=maven-90306278;downloadfilename=maven-90306278-commons-lang-2.4.pom \
           https://repo1.maven.org/maven2/commons-lang/commons-lang/2.6/commons-lang-2.6.jar;name=maven-50f11b09;downloadfilename=maven-50f11b09-commons-lang-2.6.jar \
           https://repo1.maven.org/maven2/commons-lang/commons-lang/2.6/commons-lang-2.6.pom;name=maven-ed76b889;downloadfilename=maven-ed76b889-commons-lang-2.6.pom \
           https://repo1.maven.org/maven2/commons-logging/commons-logging-api/1.1/commons-logging-api-1.1.jar;name=maven-33a4dd47;downloadfilename=maven-33a4dd47-commons-logging-api-1.1.jar \
           https://repo1.maven.org/maven2/commons-logging/commons-logging-api/1.1/commons-logging-api-1.1.pom;name=maven-69b8be61;downloadfilename=maven-69b8be61-commons-logging-api-1.1.pom \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.0.3/commons-logging-1.0.3.pom;name=maven-8c23c6e9;downloadfilename=maven-8c23c6e9-commons-logging-1.0.3.pom \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.0.4/commons-logging-1.0.4.jar;name=maven-e94af497;downloadfilename=maven-e94af497-commons-logging-1.0.4.jar \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.0.4/commons-logging-1.0.4.pom;name=maven-65d31050;downloadfilename=maven-65d31050-commons-logging-1.0.4.pom \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.0/commons-logging-1.0.pom;name=maven-52b3caa5;downloadfilename=maven-52b3caa5-commons-logging-1.0.pom \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.1.1/commons-logging-1.1.1.pom;name=maven-d0f2e16d;downloadfilename=maven-d0f2e16d-commons-logging-1.1.1.pom \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.1/commons-logging-1.1.pom;name=maven-1f68425f;downloadfilename=maven-1f68425f-commons-logging-1.1.pom \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.2/commons-logging-1.2.jar;name=maven-daddea1e;downloadfilename=maven-daddea1e-commons-logging-1.2.jar \
           https://repo1.maven.org/maven2/commons-logging/commons-logging/1.2/commons-logging-1.2.pom;name=maven-c91ab5aa;downloadfilename=maven-c91ab5aa-commons-logging-1.2.pom \
           https://repo1.maven.org/maven2/commons-validator/commons-validator/1.2.0/commons-validator-1.2.0.jar;name=maven-ad7565ec;downloadfilename=maven-ad7565ec-commons-validator-1.2.0.jar \
           https://repo1.maven.org/maven2/commons-validator/commons-validator/1.2.0/commons-validator-1.2.0.pom;name=maven-a6159f9c;downloadfilename=maven-a6159f9c-commons-validator-1.2.0.pom \
           https://repo1.maven.org/maven2/commons-validator/commons-validator/1.3.1/commons-validator-1.3.1.jar;name=maven-d3680636;downloadfilename=maven-d3680636-commons-validator-1.3.1.jar \
           https://repo1.maven.org/maven2/commons-validator/commons-validator/1.3.1/commons-validator-1.3.1.pom;name=maven-7ea241ea;downloadfilename=maven-7ea241ea-commons-validator-1.3.1.pom \
           https://repo1.maven.org/maven2/commons-validator/commons-validator/1.6/commons-validator-1.6.jar;name=maven-bd62795d;downloadfilename=maven-bd62795d-commons-validator-1.6.jar \
           https://repo1.maven.org/maven2/commons-validator/commons-validator/1.6/commons-validator-1.6.pom;name=maven-beadb4dc;downloadfilename=maven-beadb4dc-commons-validator-1.6.pom \
           https://repo1.maven.org/maven2/dom4j/dom4j/1.1/dom4j-1.1.jar;name=maven-50bd5c21;downloadfilename=maven-50bd5c21-dom4j-1.1.jar \
           https://repo1.maven.org/maven2/dom4j/dom4j/1.1/dom4j-1.1.pom;name=maven-03c18c93;downloadfilename=maven-03c18c93-dom4j-1.1.pom \
           https://d2x444wtt5plvm.cloudfront.net/release/fi/yle/tools/aws-maven/1.4.2/aws-maven-1.4.2.jar;name=maven-c02cf34e;downloadfilename=maven-c02cf34e-aws-maven-1.4.2.jar \
           https://d2x444wtt5plvm.cloudfront.net/release/fi/yle/tools/aws-maven/1.4.2/aws-maven-1.4.2.pom;name=maven-046b552a;downloadfilename=maven-046b552a-aws-maven-1.4.2.pom \
           https://repo1.maven.org/maven2/info/picocli/picocli/4.1.4/picocli-4.1.4.jar;name=maven-4649b939;downloadfilename=maven-4649b939-picocli-4.1.4.jar \
           https://repo1.maven.org/maven2/info/picocli/picocli/4.1.4/picocli-4.1.4.pom;name=maven-16795f09;downloadfilename=maven-16795f09-picocli-4.1.4.pom \
           https://repo1.maven.org/maven2/io/github/lukehutch/fast-classpath-scanner/2.21/fast-classpath-scanner-2.21.jar;name=maven-80bd0619;downloadfilename=maven-80bd0619-fast-classpath-scanner-2.21.jar \
           https://repo1.maven.org/maven2/io/github/lukehutch/fast-classpath-scanner/2.21/fast-classpath-scanner-2.21.pom;name=maven-a8f99096;downloadfilename=maven-a8f99096-fast-classpath-scanner-2.21.pom \
           https://repo1.maven.org/maven2/io/opentelemetry/opentelemetry-bom/1.49.0/opentelemetry-bom-1.49.0.pom;name=maven-44fcba73;downloadfilename=maven-44fcba73-opentelemetry-bom-1.49.0.pom \
           https://repo1.maven.org/maven2/javax/annotation/javax.annotation-api/1.2/javax.annotation-api-1.2.pom;name=maven-52d73f35;downloadfilename=maven-52d73f35-javax.annotation-api-1.2.pom \
           https://repo1.maven.org/maven2/javax/annotation/jsr250-api/1.0/jsr250-api-1.0.jar;name=maven-a1a922d0;downloadfilename=maven-a1a922d0-jsr250-api-1.0.jar \
           https://repo1.maven.org/maven2/javax/annotation/jsr250-api/1.0/jsr250-api-1.0.pom;name=maven-548b0ef6;downloadfilename=maven-548b0ef6-jsr250-api-1.0.pom \
           https://repo1.maven.org/maven2/javax/enterprise/cdi-api/1.0/cdi-api-1.0.jar;name=maven-1f10b220;downloadfilename=maven-1f10b220-cdi-api-1.0.jar \
           https://repo1.maven.org/maven2/javax/enterprise/cdi-api/1.0/cdi-api-1.0.pom;name=maven-43125840;downloadfilename=maven-43125840-cdi-api-1.0.pom \
           https://repo1.maven.org/maven2/javax/enterprise/cdi-api/1.2/cdi-api-1.2.pom;name=maven-d7d713c9;downloadfilename=maven-d7d713c9-cdi-api-1.2.pom \
           https://repo1.maven.org/maven2/javax/inject/javax.inject/1/javax.inject-1.jar;name=maven-91c77044;downloadfilename=maven-91c77044-javax.inject-1.jar \
           https://repo1.maven.org/maven2/javax/inject/javax.inject/1/javax.inject-1.pom;name=maven-943e12b1;downloadfilename=maven-943e12b1-javax.inject-1.pom \
           https://repo1.maven.org/maven2/javax/measure/jsr-275/0.9.1/jsr-275-0.9.1.jar;name=maven-3655d258;downloadfilename=maven-3655d258-jsr-275-0.9.1.jar \
           https://repo1.maven.org/maven2/javax/measure/jsr-275/0.9.1/jsr-275-0.9.1.pom;name=maven-f582fab7;downloadfilename=maven-f582fab7-jsr-275-0.9.1.pom \
           https://repo1.maven.org/maven2/javax/measure/jsr-275/1.0.0/jsr-275-1.0.0.pom;name=maven-bad4024f;downloadfilename=maven-bad4024f-jsr-275-1.0.0.pom \
           https://repo1.maven.org/maven2/javax/servlet/servlet-api/2.3/servlet-api-2.3.pom;name=maven-abb294a8;downloadfilename=maven-abb294a8-servlet-api-2.3.pom \
           https://repo1.maven.org/maven2/javax/xml/bind/jaxb-api-parent/2.3.0/jaxb-api-parent-2.3.0.pom;name=maven-76b7aac6;downloadfilename=maven-76b7aac6-jaxb-api-parent-2.3.0.pom \
           https://repo1.maven.org/maven2/javax/xml/bind/jaxb-api/2.2.11/jaxb-api-2.2.11.jar;name=maven-273d82f8;downloadfilename=maven-273d82f8-jaxb-api-2.2.11.jar \
           https://repo1.maven.org/maven2/javax/xml/bind/jaxb-api/2.2.11/jaxb-api-2.2.11.pom;name=maven-45afdb12;downloadfilename=maven-45afdb12-jaxb-api-2.2.11.pom \
           https://repo1.maven.org/maven2/javax/xml/bind/jaxb-api/2.3.0/jaxb-api-2.3.0.jar;name=maven-88300798;downloadfilename=maven-88300798-jaxb-api-2.3.0.jar \
           https://repo1.maven.org/maven2/javax/xml/bind/jaxb-api/2.3.0/jaxb-api-2.3.0.pom;name=maven-466f6e7b;downloadfilename=maven-466f6e7b-jaxb-api-2.3.0.pom \
           https://repo1.maven.org/maven2/jaxen/jaxen/1.1.6/jaxen-1.1.6.jar;name=maven-5ac9c74b;downloadfilename=maven-5ac9c74b-jaxen-1.1.6.jar \
           https://repo1.maven.org/maven2/jaxen/jaxen/1.1.6/jaxen-1.1.6.pom;name=maven-d0cdf2b8;downloadfilename=maven-d0cdf2b8-jaxen-1.1.6.pom \
           https://repo1.maven.org/maven2/joda-time/joda-time/2.8.1/joda-time-2.8.1.jar;name=maven-b4670b95;downloadfilename=maven-b4670b95-joda-time-2.8.1.jar \
           https://repo1.maven.org/maven2/joda-time/joda-time/2.8.1/joda-time-2.8.1.pom;name=maven-18ba5cfd;downloadfilename=maven-18ba5cfd-joda-time-2.8.1.pom \
           https://repo1.maven.org/maven2/junit/junit/3.8.1/junit-3.8.1.jar;name=maven-b58e4595;downloadfilename=maven-b58e4595-junit-3.8.1.jar \
           https://repo1.maven.org/maven2/junit/junit/3.8.1/junit-3.8.1.pom;name=maven-e68f3334;downloadfilename=maven-e68f3334-junit-3.8.1.pom \
           https://repo1.maven.org/maven2/junit/junit/4.12/junit-4.12.jar;name=maven-59721f08;downloadfilename=maven-59721f08-junit-4.12.jar \
           https://repo1.maven.org/maven2/junit/junit/4.12/junit-4.12.pom;name=maven-90f163f7;downloadfilename=maven-90f163f7-junit-4.12.pom \
           https://repo1.maven.org/maven2/junit/junit/4.8.2/junit-4.8.2.jar;name=maven-a2aa2c3b;downloadfilename=maven-a2aa2c3b-junit-4.8.2.jar \
           https://repo1.maven.org/maven2/junit/junit/4.8.2/junit-4.8.2.pom;name=maven-df39d34d;downloadfilename=maven-df39d34d-junit-4.8.2.pom \
           https://repo1.maven.org/maven2/log4j/log4j/1.2.12/log4j-1.2.12.jar;name=maven-dc67378c;downloadfilename=maven-dc67378c-log4j-1.2.12.jar \
           https://repo1.maven.org/maven2/log4j/log4j/1.2.12/log4j-1.2.12.pom;name=maven-cb54dedc;downloadfilename=maven-cb54dedc-log4j-1.2.12.pom \
           https://repo1.maven.org/maven2/logkit/logkit/1.0.1/logkit-1.0.1.pom;name=maven-3de328df;downloadfilename=maven-3de328df-logkit-1.0.1.pom \
           https://repo1.maven.org/maven2/net/bytebuddy/byte-buddy-agent/1.12.8/byte-buddy-agent-1.12.8.jar;name=maven-18faf4f3;downloadfilename=maven-18faf4f3-byte-buddy-agent-1.12.8.jar \
           https://repo1.maven.org/maven2/net/bytebuddy/byte-buddy-agent/1.12.8/byte-buddy-agent-1.12.8.pom;name=maven-dc6d6910;downloadfilename=maven-dc6d6910-byte-buddy-agent-1.12.8.pom \
           https://repo1.maven.org/maven2/net/bytebuddy/byte-buddy-parent/1.12.8/byte-buddy-parent-1.12.8.pom;name=maven-9e5ac637;downloadfilename=maven-9e5ac637-byte-buddy-parent-1.12.8.pom \
           https://repo1.maven.org/maven2/net/bytebuddy/byte-buddy/1.12.8/byte-buddy-1.12.8.jar;name=maven-42ba43dc;downloadfilename=maven-42ba43dc-byte-buddy-1.12.8.jar \
           https://repo1.maven.org/maven2/net/bytebuddy/byte-buddy/1.12.8/byte-buddy-1.12.8.pom;name=maven-9f867e2c;downloadfilename=maven-9f867e2c-byte-buddy-1.12.8.pom \
           https://repo1.maven.org/maven2/net/java/dev/javacc/javacc/5.0/javacc-5.0.jar;name=maven-71113161;downloadfilename=maven-71113161-javacc-5.0.jar \
           https://repo1.maven.org/maven2/net/java/dev/javacc/javacc/5.0/javacc-5.0.pom;name=maven-941660d4;downloadfilename=maven-941660d4-javacc-5.0.pom \
           https://repo1.maven.org/maven2/net/java/dev/jna/jna-platform/5.13.0/jna-platform-5.13.0.jar;name=maven-474d7b88;downloadfilename=maven-474d7b88-jna-platform-5.13.0.jar \
           https://repo1.maven.org/maven2/net/java/dev/jna/jna-platform/5.13.0/jna-platform-5.13.0.pom;name=maven-63b20c8a;downloadfilename=maven-63b20c8a-jna-platform-5.13.0.pom \
           https://repo1.maven.org/maven2/net/java/dev/jna/jna/5.13.0/jna-5.13.0.jar;name=maven-66d4f819;downloadfilename=maven-66d4f819-jna-5.13.0.jar \
           https://repo1.maven.org/maven2/net/java/dev/jna/jna/5.13.0/jna-5.13.0.pom;name=maven-f515c257;downloadfilename=maven-f515c257-jna-5.13.0.pom \
           https://repo1.maven.org/maven2/net/java/jvnet-parent/3/jvnet-parent-3.pom;name=maven-30f5789e;downloadfilename=maven-30f5789e-jvnet-parent-3.pom \
           https://repo1.maven.org/maven2/net/java/jvnet-parent/4/jvnet-parent-4.pom;name=maven-47139573;downloadfilename=maven-47139573-jvnet-parent-4.pom \
           https://repo1.maven.org/maven2/net/java/jvnet-parent/5/jvnet-parent-5.pom;name=maven-1af699f8;downloadfilename=maven-1af699f8-jvnet-parent-5.pom \
           https://repo1.maven.org/maven2/net/jcip/jcip-annotations/1.0/jcip-annotations-1.0.jar;name=maven-be580539;downloadfilename=maven-be580539-jcip-annotations-1.0.jar \
           https://repo1.maven.org/maven2/net/jcip/jcip-annotations/1.0/jcip-annotations-1.0.pom;name=maven-5c19e684;downloadfilename=maven-5c19e684-jcip-annotations-1.0.pom \
           https://repo1.maven.org/maven2/net/sf/saxon/Saxon-HE/9.9.1-2/Saxon-HE-9.9.1-2.jar;name=maven-67432703;downloadfilename=maven-67432703-Saxon-HE-9.9.1-2.jar \
           https://repo1.maven.org/maven2/net/sf/saxon/Saxon-HE/9.9.1-2/Saxon-HE-9.9.1-2.pom;name=maven-bb14fde2;downloadfilename=maven-bb14fde2-Saxon-HE-9.9.1-2.pom \
           https://repo1.maven.org/maven2/net/sf/saxon/Saxon-HE/9.9.1-6/Saxon-HE-9.9.1-6.jar;name=maven-00d1d042;downloadfilename=maven-00d1d042-Saxon-HE-9.9.1-6.jar \
           https://repo1.maven.org/maven2/net/sf/saxon/Saxon-HE/9.9.1-6/Saxon-HE-9.9.1-6.pom;name=maven-29c70b1d;downloadfilename=maven-29c70b1d-Saxon-HE-9.9.1-6.pom \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-core/6.21.0/pmd-core-6.21.0.jar;name=maven-4846de2b;downloadfilename=maven-4846de2b-pmd-core-6.21.0.jar \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-core/6.21.0/pmd-core-6.21.0.pom;name=maven-4baa678f;downloadfilename=maven-4baa678f-pmd-core-6.21.0.pom \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-java/6.21.0/pmd-java-6.21.0.jar;name=maven-2454ef55;downloadfilename=maven-2454ef55-pmd-java-6.21.0.jar \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-java/6.21.0/pmd-java-6.21.0.pom;name=maven-e1537fae;downloadfilename=maven-e1537fae-pmd-java-6.21.0.pom \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-javascript/6.21.0/pmd-javascript-6.21.0.jar;name=maven-b113e2c4;downloadfilename=maven-b113e2c4-pmd-javascript-6.21.0.jar \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-javascript/6.21.0/pmd-javascript-6.21.0.pom;name=maven-99eb111a;downloadfilename=maven-99eb111a-pmd-javascript-6.21.0.pom \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-jsp/6.21.0/pmd-jsp-6.21.0.jar;name=maven-a321696b;downloadfilename=maven-a321696b-pmd-jsp-6.21.0.jar \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd-jsp/6.21.0/pmd-jsp-6.21.0.pom;name=maven-6301ab9a;downloadfilename=maven-6301ab9a-pmd-jsp-6.21.0.pom \
           https://repo1.maven.org/maven2/net/sourceforge/pmd/pmd/6.21.0/pmd-6.21.0.pom;name=maven-0b731f46;downloadfilename=maven-0b731f46-pmd-6.21.0.pom \
           https://repo1.maven.org/maven2/net/sourceforge/saxon/saxon/9.1.0.8/saxon-9.1.0.8-dom.jar;name=maven-c6cf3ecc;downloadfilename=maven-c6cf3ecc-saxon-9.1.0.8-dom.jar \
           https://repo1.maven.org/maven2/net/sourceforge/saxon/saxon/9.1.0.8/saxon-9.1.0.8.jar;name=maven-f3dcde81;downloadfilename=maven-f3dcde81-saxon-9.1.0.8.jar \
           https://repo1.maven.org/maven2/net/sourceforge/saxon/saxon/9.1.0.8/saxon-9.1.0.8.pom;name=maven-9b0779fa;downloadfilename=maven-9b0779fa-saxon-9.1.0.8.pom \
           https://repo1.maven.org/maven2/org/antlr/antlr4-master/4.7/antlr4-master-4.7.pom;name=maven-e9eb2598;downloadfilename=maven-e9eb2598-antlr4-master-4.7.pom \
           https://repo1.maven.org/maven2/org/antlr/antlr4-master/4.8-1/antlr4-master-4.8-1.pom;name=maven-ad827646;downloadfilename=maven-ad827646-antlr4-master-4.8-1.pom \
           https://repo1.maven.org/maven2/org/antlr/antlr4-runtime/4.7/antlr4-runtime-4.7.jar;name=maven-2a61943f;downloadfilename=maven-2a61943f-antlr4-runtime-4.7.jar \
           https://repo1.maven.org/maven2/org/antlr/antlr4-runtime/4.7/antlr4-runtime-4.7.pom;name=maven-666828d6;downloadfilename=maven-666828d6-antlr4-runtime-4.7.pom \
           https://repo1.maven.org/maven2/org/antlr/antlr4-runtime/4.8-1/antlr4-runtime-4.8-1.jar;name=maven-bdcf5810;downloadfilename=maven-bdcf5810-antlr4-runtime-4.8-1.jar \
           https://repo1.maven.org/maven2/org/antlr/antlr4-runtime/4.8-1/antlr4-runtime-4.8-1.pom;name=maven-ab60bcd5;downloadfilename=maven-ab60bcd5-antlr4-runtime-4.8-1.pom \
           https://repo1.maven.org/maven2/org/apache/ant/ant-launcher/1.10.7/ant-launcher-1.10.7.jar;name=maven-749d131a;downloadfilename=maven-749d131a-ant-launcher-1.10.7.jar \
           https://repo1.maven.org/maven2/org/apache/ant/ant-launcher/1.10.7/ant-launcher-1.10.7.pom;name=maven-ac380443;downloadfilename=maven-ac380443-ant-launcher-1.10.7.pom \
           https://repo1.maven.org/maven2/org/apache/ant/ant-parent/1.10.7/ant-parent-1.10.7.pom;name=maven-96c43215;downloadfilename=maven-96c43215-ant-parent-1.10.7.pom \
           https://repo1.maven.org/maven2/org/apache/ant/ant/1.10.7/ant-1.10.7.jar;name=maven-dab4d3b2;downloadfilename=maven-dab4d3b2-ant-1.10.7.jar \
           https://repo1.maven.org/maven2/org/apache/ant/ant/1.10.7/ant-1.10.7.pom;name=maven-e85a7654;downloadfilename=maven-e85a7654-ant-1.10.7.pom \
           https://repo1.maven.org/maven2/org/apache/apache/1/apache-1.pom;name=maven-1a787a6e;downloadfilename=maven-1a787a6e-apache-1.pom \
           https://repo1.maven.org/maven2/org/apache/apache/10/apache-10.pom;name=maven-802feece;downloadfilename=maven-802feece-apache-10.pom \
           https://repo1.maven.org/maven2/org/apache/apache/11/apache-11.pom;name=maven-9a4fb5ad;downloadfilename=maven-9a4fb5ad-apache-11.pom \
           https://repo1.maven.org/maven2/org/apache/apache/13/apache-13.pom;name=maven-ff513db0;downloadfilename=maven-ff513db0-apache-13.pom \
           https://repo1.maven.org/maven2/org/apache/apache/14/apache-14.pom;name=maven-4c3acb6a;downloadfilename=maven-4c3acb6a-apache-14.pom \
           https://repo1.maven.org/maven2/org/apache/apache/15/apache-15.pom;name=maven-36c2f2f9;downloadfilename=maven-36c2f2f9-apache-15.pom \
           https://repo1.maven.org/maven2/org/apache/apache/16/apache-16.pom;name=maven-9f85ff2f;downloadfilename=maven-9f85ff2f-apache-16.pom \
           https://repo1.maven.org/maven2/org/apache/apache/17/apache-17.pom;name=maven-398044b7;downloadfilename=maven-398044b7-apache-17.pom \
           https://repo1.maven.org/maven2/org/apache/apache/18/apache-18.pom;name=maven-78313072;downloadfilename=maven-78313072-apache-18.pom \
           https://repo1.maven.org/maven2/org/apache/apache/19/apache-19.pom;name=maven-91f7a330;downloadfilename=maven-91f7a330-apache-19.pom \
           https://repo1.maven.org/maven2/org/apache/apache/2/apache-2.pom;name=maven-c0242e48;downloadfilename=maven-c0242e48-apache-2.pom \
           https://repo1.maven.org/maven2/org/apache/apache/21/apache-21.pom;name=maven-af10c108;downloadfilename=maven-af10c108-apache-21.pom \
           https://repo1.maven.org/maven2/org/apache/apache/23/apache-23.pom;name=maven-bc10624e;downloadfilename=maven-bc10624e-apache-23.pom \
           https://repo1.maven.org/maven2/org/apache/apache/25/apache-25.pom;name=maven-e68fc19a;downloadfilename=maven-e68fc19a-apache-25.pom \
           https://repo1.maven.org/maven2/org/apache/apache/26/apache-26.pom;name=maven-765b9c71;downloadfilename=maven-765b9c71-apache-26.pom \
           https://repo1.maven.org/maven2/org/apache/apache/27/apache-27.pom;name=maven-b2b0fc69;downloadfilename=maven-b2b0fc69-apache-27.pom \
           https://repo1.maven.org/maven2/org/apache/apache/29/apache-29.pom;name=maven-3e490371;downloadfilename=maven-3e490371-apache-29.pom \
           https://repo1.maven.org/maven2/org/apache/apache/3/apache-3.pom;name=maven-393c50af;downloadfilename=maven-393c50af-apache-3.pom \
           https://repo1.maven.org/maven2/org/apache/apache/32/apache-32.pom;name=maven-cfd872c0;downloadfilename=maven-cfd872c0-apache-32.pom \
           https://repo1.maven.org/maven2/org/apache/apache/4/apache-4.pom;name=maven-9e9323a2;downloadfilename=maven-9e9323a2-apache-4.pom \
           https://repo1.maven.org/maven2/org/apache/apache/5/apache-5.pom;name=maven-1933a603;downloadfilename=maven-1933a603-apache-5.pom \
           https://repo1.maven.org/maven2/org/apache/apache/6/apache-6.pom;name=maven-12edb509;downloadfilename=maven-12edb509-apache-6.pom \
           https://repo1.maven.org/maven2/org/apache/apache/7/apache-7.pom;name=maven-1397ce1d;downloadfilename=maven-1397ce1d-apache-7.pom \
           https://repo1.maven.org/maven2/org/apache/apache/9/apache-9.pom;name=maven-4946e60a;downloadfilename=maven-4946e60a-apache-9.pom \
           https://repo1.maven.org/maven2/org/apache/bcel/bcel/6.4.1/bcel-6.4.1.jar;name=maven-cf2e5187;downloadfilename=maven-cf2e5187-bcel-6.4.1.jar \
           https://repo1.maven.org/maven2/org/apache/bcel/bcel/6.4.1/bcel-6.4.1.pom;name=maven-442bb70a;downloadfilename=maven-442bb70a-bcel-6.4.1.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-compress/1.19/commons-compress-1.19.jar;name=maven-ff2d59fa;downloadfilename=maven-ff2d59fa-commons-compress-1.19.jar \
           https://repo1.maven.org/maven2/org/apache/commons/commons-compress/1.19/commons-compress-1.19.pom;name=maven-9d5a690d;downloadfilename=maven-9d5a690d-commons-compress-1.19.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-compress/1.21/commons-compress-1.21.pom;name=maven-675bb023;downloadfilename=maven-675bb023-commons-compress-1.21.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-compress/1.23.0/commons-compress-1.23.0.jar;name=maven-c267f171;downloadfilename=maven-c267f171-commons-compress-1.23.0.jar \
           https://repo1.maven.org/maven2/org/apache/commons/commons-compress/1.23.0/commons-compress-1.23.0.pom;name=maven-59dc1214;downloadfilename=maven-59dc1214-commons-compress-1.23.0.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.12.0/commons-lang3-3.12.0.jar;name=maven-d919d904;downloadfilename=maven-d919d904-commons-lang3-3.12.0.jar \
           https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.12.0/commons-lang3-3.12.0.pom;name=maven-82d31f1d;downloadfilename=maven-82d31f1d-commons-lang3-3.12.0.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.5/commons-lang3-3.5.pom;name=maven-45e7fbb2;downloadfilename=maven-45e7fbb2-commons-lang3-3.5.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.8.1/commons-lang3-3.8.1.jar;name=maven-dac807f6;downloadfilename=maven-dac807f6-commons-lang3-3.8.1.jar \
           https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.8.1/commons-lang3-3.8.1.pom;name=maven-ec8e09f7;downloadfilename=maven-ec8e09f7-commons-lang3-3.8.1.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.9/commons-lang3-3.9.jar;name=maven-de2e1dcd;downloadfilename=maven-de2e1dcd-commons-lang3-3.9.jar \
           https://repo1.maven.org/maven2/org/apache/commons/commons-lang3/3.9/commons-lang3-3.9.pom;name=maven-a4022429;downloadfilename=maven-a4022429-commons-lang3-3.9.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/10/commons-parent-10.pom;name=maven-089f7612;downloadfilename=maven-089f7612-commons-parent-10.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/11/commons-parent-11.pom;name=maven-b9e0306f;downloadfilename=maven-b9e0306f-commons-parent-11.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/14/commons-parent-14.pom;name=maven-24f2e52b;downloadfilename=maven-24f2e52b-commons-parent-14.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/17/commons-parent-17.pom;name=maven-96e718ba;downloadfilename=maven-96e718ba-commons-parent-17.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/25/commons-parent-25.pom;name=maven-467ae650;downloadfilename=maven-467ae650-commons-parent-25.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/32/commons-parent-32.pom;name=maven-e4d258af;downloadfilename=maven-e4d258af-commons-parent-32.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/33/commons-parent-33.pom;name=maven-53d00113;downloadfilename=maven-53d00113-commons-parent-33.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/34/commons-parent-34.pom;name=maven-3a2e69d0;downloadfilename=maven-3a2e69d0-commons-parent-34.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/35/commons-parent-35.pom;name=maven-7098a1ab;downloadfilename=maven-7098a1ab-commons-parent-35.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/39/commons-parent-39.pom;name=maven-87cd27e1;downloadfilename=maven-87cd27e1-commons-parent-39.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/41/commons-parent-41.pom;name=maven-b2877c80;downloadfilename=maven-b2877c80-commons-parent-41.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/42/commons-parent-42.pom;name=maven-cd313494;downloadfilename=maven-cd313494-commons-parent-42.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/47/commons-parent-47.pom;name=maven-8a8ecb57;downloadfilename=maven-8a8ecb57-commons-parent-47.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/48/commons-parent-48.pom;name=maven-1e1f7de9;downloadfilename=maven-1e1f7de9-commons-parent-48.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/49/commons-parent-49.pom;name=maven-25d61f14;downloadfilename=maven-25d61f14-commons-parent-49.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/5/commons-parent-5.pom;name=maven-8bd632c0;downloadfilename=maven-8bd632c0-commons-parent-5.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/50/commons-parent-50.pom;name=maven-7b7a2db3;downloadfilename=maven-7b7a2db3-commons-parent-50.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/52/commons-parent-52.pom;name=maven-75dbe8f3;downloadfilename=maven-75dbe8f3-commons-parent-52.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/56/commons-parent-56.pom;name=maven-560c7051;downloadfilename=maven-560c7051-commons-parent-56.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/7/commons-parent-7.pom;name=maven-01e97067;downloadfilename=maven-01e97067-commons-parent-7.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/71/commons-parent-71.pom;name=maven-95b7be70;downloadfilename=maven-95b7be70-commons-parent-71.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-parent/9/commons-parent-9.pom;name=maven-5331b7d3;downloadfilename=maven-5331b7d3-commons-parent-9.pom \
           https://repo1.maven.org/maven2/org/apache/commons/commons-pool2/2.2/commons-pool2-2.2.jar;name=maven-8780b3bb;downloadfilename=maven-8780b3bb-commons-pool2-2.2.jar \
           https://repo1.maven.org/maven2/org/apache/commons/commons-pool2/2.2/commons-pool2-2.2.pom;name=maven-48f965e8;downloadfilename=maven-48f965e8-commons-pool2-2.2.pom \
           https://repo1.maven.org/maven2/org/apache/geronimo/genesis/genesis-default-flava/2.0/genesis-default-flava-2.0.pom;name=maven-08e6e146;downloadfilename=maven-08e6e146-genesis-default-flava-2.0.pom \
           https://repo1.maven.org/maven2/org/apache/geronimo/genesis/genesis-java5-flava/2.0/genesis-java5-flava-2.0.pom;name=maven-e7c5358b;downloadfilename=maven-e7c5358b-genesis-java5-flava-2.0.pom \
           https://repo1.maven.org/maven2/org/apache/geronimo/genesis/genesis/2.0/genesis-2.0.pom;name=maven-b9ed2f9d;downloadfilename=maven-b9ed2f9d-genesis-2.0.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/client5/httpclient5-parent/5.6.1/httpclient5-parent-5.6.1.pom;name=maven-8b060e6a;downloadfilename=maven-8b060e6a-httpclient5-parent-5.6.1.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/client5/httpclient5/5.6.1/httpclient5-5.6.1.jar;name=maven-1e3d8444;downloadfilename=maven-1e3d8444-httpclient5-5.6.1.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/client5/httpclient5/5.6.1/httpclient5-5.6.1.pom;name=maven-64da6b29;downloadfilename=maven-64da6b29-httpclient5-5.6.1.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/core5/httpcore5-h2/5.4/httpcore5-h2-5.4.jar;name=maven-2e0f4ace;downloadfilename=maven-2e0f4ace-httpcore5-h2-5.4.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/core5/httpcore5-h2/5.4/httpcore5-h2-5.4.pom;name=maven-18d33d18;downloadfilename=maven-18d33d18-httpcore5-h2-5.4.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/core5/httpcore5-parent/5.4.2/httpcore5-parent-5.4.2.pom;name=maven-d8ef0400;downloadfilename=maven-d8ef0400-httpcore5-parent-5.4.2.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/core5/httpcore5-parent/5.4/httpcore5-parent-5.4.pom;name=maven-ae372a13;downloadfilename=maven-ae372a13-httpcore5-parent-5.4.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/core5/httpcore5/5.4.2/httpcore5-5.4.2.jar;name=maven-7c34a255;downloadfilename=maven-7c34a255-httpcore5-5.4.2.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/core5/httpcore5/5.4.2/httpcore5-5.4.2.pom;name=maven-b9705fa6;downloadfilename=maven-b9705fa6-httpcore5-5.4.2.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/core5/httpcore5/5.4/httpcore5-5.4.pom;name=maven-39f9d447;downloadfilename=maven-39f9d447-httpcore5-5.4.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.0.2/httpclient-4.0.2.jar;name=maven-377e9635;downloadfilename=maven-377e9635-httpclient-4.0.2.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.0.2/httpclient-4.0.2.pom;name=maven-1c0a5ab5;downloadfilename=maven-1c0a5ab5-httpclient-4.0.2.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.13/httpclient-4.5.13.jar;name=maven-6fe9026a;downloadfilename=maven-6fe9026a-httpclient-4.5.13.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.13/httpclient-4.5.13.pom;name=maven-78eb9ada;downloadfilename=maven-78eb9ada-httpclient-4.5.13.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.3/httpclient-4.5.3.jar;name=maven-db3d1b6c;downloadfilename=maven-db3d1b6c-httpclient-4.5.3.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.3/httpclient-4.5.3.pom;name=maven-cde57503;downloadfilename=maven-cde57503-httpclient-4.5.3.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.5/httpclient-4.5.5.jar;name=maven-7e977244;downloadfilename=maven-7e977244-httpclient-4.5.5.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.5/httpclient-4.5.5.pom;name=maven-db3b0198;downloadfilename=maven-db3b0198-httpclient-4.5.5.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.8/httpclient-4.5.8.jar;name=maven-bebc085f;downloadfilename=maven-bebc085f-httpclient-4.5.8.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.8/httpclient-4.5.8.pom;name=maven-d4031d38;downloadfilename=maven-d4031d38-httpclient-4.5.8.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-client/4.0.2/httpcomponents-client-4.0.2.pom;name=maven-d6b6540b;downloadfilename=maven-d6b6540b-httpcomponents-client-4.0.2.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-client/4.5.13/httpcomponents-client-4.5.13.pom;name=maven-9cba594c;downloadfilename=maven-9cba594c-httpcomponents-client-4.5.13.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-client/4.5.3/httpcomponents-client-4.5.3.pom;name=maven-43c7d297;downloadfilename=maven-43c7d297-httpcomponents-client-4.5.3.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-client/4.5.5/httpcomponents-client-4.5.5.pom;name=maven-1445d012;downloadfilename=maven-1445d012-httpcomponents-client-4.5.5.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-client/4.5.8/httpcomponents-client-4.5.8.pom;name=maven-2f332b4b;downloadfilename=maven-2f332b4b-httpcomponents-client-4.5.8.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-core/4.0.1/httpcomponents-core-4.0.1.pom;name=maven-70d3b2bb;downloadfilename=maven-70d3b2bb-httpcomponents-core-4.0.1.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-core/4.4.11/httpcomponents-core-4.4.11.pom;name=maven-12360ba1;downloadfilename=maven-12360ba1-httpcomponents-core-4.4.11.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-core/4.4.13/httpcomponents-core-4.4.13.pom;name=maven-c554e700;downloadfilename=maven-c554e700-httpcomponents-core-4.4.13.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-core/4.4.16/httpcomponents-core-4.4.16.pom;name=maven-f2d75a2c;downloadfilename=maven-f2d75a2c-httpcomponents-core-4.4.16.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-core/4.4.6/httpcomponents-core-4.4.6.pom;name=maven-2a3cb532;downloadfilename=maven-2a3cb532-httpcomponents-core-4.4.6.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-core/4.4.9/httpcomponents-core-4.4.9.pom;name=maven-32e66095;downloadfilename=maven-32e66095-httpcomponents-core-4.4.9.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-parent/10/httpcomponents-parent-10.pom;name=maven-caaf967d;downloadfilename=maven-caaf967d-httpcomponents-parent-10.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-parent/11/httpcomponents-parent-11.pom;name=maven-a901f87b;downloadfilename=maven-a901f87b-httpcomponents-parent-11.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-parent/14/httpcomponents-parent-14.pom;name=maven-5dceb6ab;downloadfilename=maven-5dceb6ab-httpcomponents-parent-14.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcomponents-parent/9/httpcomponents-parent-9.pom;name=maven-2656c7e4;downloadfilename=maven-2656c7e4-httpcomponents-parent-9.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.0.1/httpcore-4.0.1.jar;name=maven-3b6bf92a;downloadfilename=maven-3b6bf92a-httpcore-4.0.1.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.0.1/httpcore-4.0.1.pom;name=maven-d1f666e3;downloadfilename=maven-d1f666e3-httpcore-4.0.1.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.11/httpcore-4.4.11.jar;name=maven-d799522d;downloadfilename=maven-d799522d-httpcore-4.4.11.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.11/httpcore-4.4.11.pom;name=maven-d5611b46;downloadfilename=maven-d5611b46-httpcore-4.4.11.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.13/httpcore-4.4.13.pom;name=maven-8f812d9f;downloadfilename=maven-8f812d9f-httpcore-4.4.13.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.16/httpcore-4.4.16.jar;name=maven-6c9b3dd1;downloadfilename=maven-6c9b3dd1-httpcore-4.4.16.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.16/httpcore-4.4.16.pom;name=maven-3cbad849;downloadfilename=maven-3cbad849-httpcore-4.4.16.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.6/httpcore-4.4.6.jar;name=maven-d7f853de;downloadfilename=maven-d7f853de-httpcore-4.4.6.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.6/httpcore-4.4.6.pom;name=maven-398285cf;downloadfilename=maven-398285cf-httpcore-4.4.6.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.9/httpcore-4.4.9.jar;name=maven-1b4a1c0b;downloadfilename=maven-1b4a1c0b-httpcore-4.4.9.jar \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.9/httpcore-4.4.9.pom;name=maven-6e94bd77;downloadfilename=maven-6e94bd77-httpcore-4.4.9.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/project/4.0/project-4.0.pom;name=maven-a35e70c7;downloadfilename=maven-a35e70c7-project-4.0.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/project/4.1/project-4.1.pom;name=maven-dcd740b6;downloadfilename=maven-dcd740b6-project-4.1.pom \
           https://repo1.maven.org/maven2/org/apache/httpcomponents/project/7/project-7.pom;name=maven-3d6eba42;downloadfilename=maven-3d6eba42-project-7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.1.2/doxia-core-1.1.2.jar;name=maven-bc5ad57d;downloadfilename=maven-bc5ad57d-doxia-core-1.1.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.1.2/doxia-core-1.1.2.pom;name=maven-0d09c33c;downloadfilename=maven-0d09c33c-doxia-core-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.2/doxia-core-1.2.jar;name=maven-bb0926bf;downloadfilename=maven-bb0926bf-doxia-core-1.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.2/doxia-core-1.2.pom;name=maven-2fd92d9c;downloadfilename=maven-2fd92d9c-doxia-core-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.4/doxia-core-1.4.pom;name=maven-3bbd1bd2;downloadfilename=maven-3bbd1bd2-doxia-core-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.7/doxia-core-1.7.jar;name=maven-33e4a3e5;downloadfilename=maven-33e4a3e5-doxia-core-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.7/doxia-core-1.7.pom;name=maven-0d0882a3;downloadfilename=maven-0d0882a3-doxia-core-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.9.1/doxia-core-1.9.1.jar;name=maven-04aac492;downloadfilename=maven-04aac492-doxia-core-1.9.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-core/1.9.1/doxia-core-1.9.1.pom;name=maven-e653c98f;downloadfilename=maven-e653c98f-doxia-core-1.9.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.1.2/doxia-decoration-model-1.1.2.jar;name=maven-a797fc74;downloadfilename=maven-a797fc74-doxia-decoration-model-1.1.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.1.2/doxia-decoration-model-1.1.2.pom;name=maven-df48c49f;downloadfilename=maven-df48c49f-doxia-decoration-model-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.2/doxia-decoration-model-1.2.pom;name=maven-1b57f116;downloadfilename=maven-1b57f116-doxia-decoration-model-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.4/doxia-decoration-model-1.4.jar;name=maven-3296884a;downloadfilename=maven-3296884a-doxia-decoration-model-1.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.4/doxia-decoration-model-1.4.pom;name=maven-aca9bc8a;downloadfilename=maven-aca9bc8a-doxia-decoration-model-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.6/doxia-decoration-model-1.6.pom;name=maven-1dce1081;downloadfilename=maven-1dce1081-doxia-decoration-model-1.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.7.4/doxia-decoration-model-1.7.4.pom;name=maven-8e3bb251;downloadfilename=maven-8e3bb251-doxia-decoration-model-1.7.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.7/doxia-decoration-model-1.7.jar;name=maven-e1a1b4f9;downloadfilename=maven-e1a1b4f9-doxia-decoration-model-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.7/doxia-decoration-model-1.7.pom;name=maven-c5931378;downloadfilename=maven-c5931378-doxia-decoration-model-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.9.2/doxia-decoration-model-1.9.2.jar;name=maven-50592907;downloadfilename=maven-50592907-doxia-decoration-model-1.9.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-decoration-model/1.9.2/doxia-decoration-model-1.9.2.pom;name=maven-ca2bdfc6;downloadfilename=maven-ca2bdfc6-doxia-decoration-model-1.9.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-integration-tools/1.6/doxia-integration-tools-1.6.jar;name=maven-c46e6191;downloadfilename=maven-c46e6191-doxia-integration-tools-1.6.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-integration-tools/1.6/doxia-integration-tools-1.6.pom;name=maven-74f8d40b;downloadfilename=maven-74f8d40b-doxia-integration-tools-1.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-integration-tools/1.9.2/doxia-integration-tools-1.9.2.jar;name=maven-59f1dbdd;downloadfilename=maven-59f1dbdd-doxia-integration-tools-1.9.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-integration-tools/1.9.2/doxia-integration-tools-1.9.2.pom;name=maven-98e531d5;downloadfilename=maven-98e531d5-doxia-integration-tools-1.9.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.1.2/doxia-logging-api-1.1.2.jar;name=maven-5d932358;downloadfilename=maven-5d932358-doxia-logging-api-1.1.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.1.2/doxia-logging-api-1.1.2.pom;name=maven-9ea28a94;downloadfilename=maven-9ea28a94-doxia-logging-api-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.2/doxia-logging-api-1.2.pom;name=maven-21fe26f5;downloadfilename=maven-21fe26f5-doxia-logging-api-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.4/doxia-logging-api-1.4.jar;name=maven-2c422e15;downloadfilename=maven-2c422e15-doxia-logging-api-1.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.4/doxia-logging-api-1.4.pom;name=maven-9333d4ee;downloadfilename=maven-9333d4ee-doxia-logging-api-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.6/doxia-logging-api-1.6.pom;name=maven-dc905155;downloadfilename=maven-dc905155-doxia-logging-api-1.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.7/doxia-logging-api-1.7.jar;name=maven-d825854c;downloadfilename=maven-d825854c-doxia-logging-api-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.7/doxia-logging-api-1.7.pom;name=maven-456851e2;downloadfilename=maven-456851e2-doxia-logging-api-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.9.1/doxia-logging-api-1.9.1.jar;name=maven-1bb10773;downloadfilename=maven-1bb10773-doxia-logging-api-1.9.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-logging-api/1.9.1/doxia-logging-api-1.9.1.pom;name=maven-2edb9900;downloadfilename=maven-2edb9900-doxia-logging-api-1.9.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-fml/1.1.2/doxia-module-fml-1.1.2.jar;name=maven-99cfc10c;downloadfilename=maven-99cfc10c-doxia-module-fml-1.1.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-fml/1.1.2/doxia-module-fml-1.1.2.pom;name=maven-6d8b379a;downloadfilename=maven-6d8b379a-doxia-module-fml-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-fml/1.2/doxia-module-fml-1.2.pom;name=maven-e1c8d004;downloadfilename=maven-e1c8d004-doxia-module-fml-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-fml/1.4/doxia-module-fml-1.4.jar;name=maven-e606d636;downloadfilename=maven-e606d636-doxia-module-fml-1.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-fml/1.4/doxia-module-fml-1.4.pom;name=maven-30c8a2c7;downloadfilename=maven-30c8a2c7-doxia-module-fml-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-fml/1.7/doxia-module-fml-1.7.jar;name=maven-ceee66de;downloadfilename=maven-ceee66de-doxia-module-fml-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-fml/1.7/doxia-module-fml-1.7.pom;name=maven-ffe8434f;downloadfilename=maven-ffe8434f-doxia-module-fml-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.1.2/doxia-module-xhtml-1.1.2.jar;name=maven-013f5703;downloadfilename=maven-013f5703-doxia-module-xhtml-1.1.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.1.2/doxia-module-xhtml-1.1.2.pom;name=maven-eef32629;downloadfilename=maven-eef32629-doxia-module-xhtml-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.2/doxia-module-xhtml-1.2.pom;name=maven-4c9e42e3;downloadfilename=maven-4c9e42e3-doxia-module-xhtml-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.4/doxia-module-xhtml-1.4.jar;name=maven-7716473f;downloadfilename=maven-7716473f-doxia-module-xhtml-1.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.4/doxia-module-xhtml-1.4.pom;name=maven-b9ecbe2f;downloadfilename=maven-b9ecbe2f-doxia-module-xhtml-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.7/doxia-module-xhtml-1.7.jar;name=maven-de41a9b9;downloadfilename=maven-de41a9b9-doxia-module-xhtml-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.7/doxia-module-xhtml-1.7.pom;name=maven-2f7c916d;downloadfilename=maven-2f7c916d-doxia-module-xhtml-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.9.1/doxia-module-xhtml-1.9.1.jar;name=maven-88fa59c5;downloadfilename=maven-88fa59c5-doxia-module-xhtml-1.9.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml/1.9.1/doxia-module-xhtml-1.9.1.pom;name=maven-fab2b577;downloadfilename=maven-fab2b577-doxia-module-xhtml-1.9.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml5/1.9.1/doxia-module-xhtml5-1.9.1.jar;name=maven-1025e31c;downloadfilename=maven-1025e31c-doxia-module-xhtml5-1.9.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-module-xhtml5/1.9.1/doxia-module-xhtml5-1.9.1.pom;name=maven-af644cd9;downloadfilename=maven-af644cd9-doxia-module-xhtml5-1.9.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-modules/1.1.2/doxia-modules-1.1.2.pom;name=maven-b9c1c307;downloadfilename=maven-b9c1c307-doxia-modules-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-modules/1.2/doxia-modules-1.2.pom;name=maven-e36e2e5e;downloadfilename=maven-e36e2e5e-doxia-modules-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-modules/1.4/doxia-modules-1.4.pom;name=maven-a91f1d7b;downloadfilename=maven-a91f1d7b-doxia-modules-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-modules/1.7/doxia-modules-1.7.pom;name=maven-08a63724;downloadfilename=maven-08a63724-doxia-modules-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-modules/1.9.1/doxia-modules-1.9.1.pom;name=maven-d52c52f6;downloadfilename=maven-d52c52f6-doxia-modules-1.9.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.0/doxia-sink-api-1.0.jar;name=maven-1cd68e9b;downloadfilename=maven-1cd68e9b-doxia-sink-api-1.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.0/doxia-sink-api-1.0.pom;name=maven-50d699f8;downloadfilename=maven-50d699f8-doxia-sink-api-1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.1.2/doxia-sink-api-1.1.2.pom;name=maven-953167b1;downloadfilename=maven-953167b1-doxia-sink-api-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.2/doxia-sink-api-1.2.pom;name=maven-7d0846d2;downloadfilename=maven-7d0846d2-doxia-sink-api-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.4/doxia-sink-api-1.4.jar;name=maven-c72be063;downloadfilename=maven-c72be063-doxia-sink-api-1.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.4/doxia-sink-api-1.4.pom;name=maven-ca39e6d7;downloadfilename=maven-ca39e6d7-doxia-sink-api-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.7/doxia-sink-api-1.7.jar;name=maven-e176691e;downloadfilename=maven-e176691e-doxia-sink-api-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.7/doxia-sink-api-1.7.pom;name=maven-05f6a72f;downloadfilename=maven-05f6a72f-doxia-sink-api-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.9.1/doxia-sink-api-1.9.1.jar;name=maven-0e48899a;downloadfilename=maven-0e48899a-doxia-sink-api-1.9.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sink-api/1.9.1/doxia-sink-api-1.9.1.pom;name=maven-faa99645;downloadfilename=maven-faa99645-doxia-sink-api-1.9.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.1.2/doxia-site-renderer-1.1.2.jar;name=maven-5611125e;downloadfilename=maven-5611125e-doxia-site-renderer-1.1.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.1.2/doxia-site-renderer-1.1.2.pom;name=maven-d1ca9ca3;downloadfilename=maven-d1ca9ca3-doxia-site-renderer-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.2/doxia-site-renderer-1.2.pom;name=maven-4548d0b9;downloadfilename=maven-4548d0b9-doxia-site-renderer-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.4/doxia-site-renderer-1.4.jar;name=maven-aeb703af;downloadfilename=maven-aeb703af-doxia-site-renderer-1.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.4/doxia-site-renderer-1.4.pom;name=maven-7b5b2485;downloadfilename=maven-7b5b2485-doxia-site-renderer-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.7.4/doxia-site-renderer-1.7.4.pom;name=maven-a10e2840;downloadfilename=maven-a10e2840-doxia-site-renderer-1.7.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.7/doxia-site-renderer-1.7.jar;name=maven-7a75e19e;downloadfilename=maven-7a75e19e-doxia-site-renderer-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.7/doxia-site-renderer-1.7.pom;name=maven-aedb973f;downloadfilename=maven-aedb973f-doxia-site-renderer-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.9.2/doxia-site-renderer-1.9.2.jar;name=maven-d49565b4;downloadfilename=maven-d49565b4-doxia-site-renderer-1.9.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-site-renderer/1.9.2/doxia-site-renderer-1.9.2.pom;name=maven-134213b2;downloadfilename=maven-134213b2-doxia-site-renderer-1.9.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sitetools/1.1.2/doxia-sitetools-1.1.2.pom;name=maven-58121c62;downloadfilename=maven-58121c62-doxia-sitetools-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sitetools/1.2/doxia-sitetools-1.2.pom;name=maven-8a1517be;downloadfilename=maven-8a1517be-doxia-sitetools-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sitetools/1.4/doxia-sitetools-1.4.pom;name=maven-9eafbabb;downloadfilename=maven-9eafbabb-doxia-sitetools-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sitetools/1.6/doxia-sitetools-1.6.pom;name=maven-e7f490d0;downloadfilename=maven-e7f490d0-doxia-sitetools-1.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sitetools/1.7.4/doxia-sitetools-1.7.4.pom;name=maven-62e4b8dd;downloadfilename=maven-62e4b8dd-doxia-sitetools-1.7.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sitetools/1.7/doxia-sitetools-1.7.pom;name=maven-eb35d534;downloadfilename=maven-eb35d534-doxia-sitetools-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-sitetools/1.9.2/doxia-sitetools-1.9.2.pom;name=maven-145b60f4;downloadfilename=maven-145b60f4-doxia-sitetools-1.9.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-skin-model/1.7.4/doxia-skin-model-1.7.4.pom;name=maven-ded04d7a;downloadfilename=maven-ded04d7a-doxia-skin-model-1.7.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-skin-model/1.7/doxia-skin-model-1.7.jar;name=maven-dd4f862c;downloadfilename=maven-dd4f862c-doxia-skin-model-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-skin-model/1.7/doxia-skin-model-1.7.pom;name=maven-2345559a;downloadfilename=maven-2345559a-doxia-skin-model-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-skin-model/1.9.2/doxia-skin-model-1.9.2.jar;name=maven-44020308;downloadfilename=maven-44020308-doxia-skin-model-1.9.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-skin-model/1.9.2/doxia-skin-model-1.9.2.pom;name=maven-a4e2a116;downloadfilename=maven-a4e2a116-doxia-skin-model-1.9.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia-tools/3/doxia-tools-3.pom;name=maven-a8987f7c;downloadfilename=maven-a8987f7c-doxia-tools-3.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia/1.0/doxia-1.0.pom;name=maven-38246291;downloadfilename=maven-38246291-doxia-1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia/1.1.2/doxia-1.1.2.pom;name=maven-78bf5503;downloadfilename=maven-78bf5503-doxia-1.1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia/1.2/doxia-1.2.pom;name=maven-472ab9bc;downloadfilename=maven-472ab9bc-doxia-1.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia/1.4/doxia-1.4.pom;name=maven-f290a2ea;downloadfilename=maven-f290a2ea-doxia-1.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia/1.6/doxia-1.6.pom;name=maven-7691ffac;downloadfilename=maven-7691ffac-doxia-1.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia/1.7/doxia-1.7.pom;name=maven-bf4d8dc5;downloadfilename=maven-bf4d8dc5-doxia-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/doxia/doxia/1.9.1/doxia-1.9.1.pom;name=maven-bbc05da5;downloadfilename=maven-bbc05da5-doxia-1.9.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-aether-provider/3.0/maven-aether-provider-3.0.jar;name=maven-1205a1f2;downloadfilename=maven-1205a1f2-maven-aether-provider-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-aether-provider/3.0/maven-aether-provider-3.0.pom;name=maven-755c07a1;downloadfilename=maven-755c07a1-maven-aether-provider-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-aether-provider/3.2.5/maven-aether-provider-3.2.5.jar;name=maven-703944b9;downloadfilename=maven-703944b9-maven-aether-provider-3.2.5.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-aether-provider/3.2.5/maven-aether-provider-3.2.5.pom;name=maven-317d515c;downloadfilename=maven-317d515c-maven-aether-provider-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-archiver/3.5.0/maven-archiver-3.5.0.jar;name=maven-44da564e;downloadfilename=maven-44da564e-maven-archiver-3.5.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-archiver/3.5.0/maven-archiver-3.5.0.pom;name=maven-3013b3b9;downloadfilename=maven-3013b3b9-maven-archiver-3.5.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-archiver/3.6.0/maven-archiver-3.6.0.jar;name=maven-02022152;downloadfilename=maven-02022152-maven-archiver-3.6.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-archiver/3.6.0/maven-archiver-3.6.0.pom;name=maven-56039535;downloadfilename=maven-56039535-maven-archiver-3.6.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact-manager/2.0.10/maven-artifact-manager-2.0.10.pom;name=maven-69cba109;downloadfilename=maven-69cba109-maven-artifact-manager-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact-manager/2.0.2/maven-artifact-manager-2.0.2.jar;name=maven-3ceec8c6;downloadfilename=maven-3ceec8c6-maven-artifact-manager-2.0.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact-manager/2.0.2/maven-artifact-manager-2.0.2.pom;name=maven-94348507;downloadfilename=maven-94348507-maven-artifact-manager-2.0.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact-manager/2.2.1/maven-artifact-manager-2.2.1.pom;name=maven-ecf58351;downloadfilename=maven-ecf58351-maven-artifact-manager-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/2.0.10/maven-artifact-2.0.10.pom;name=maven-d2165ca9;downloadfilename=maven-d2165ca9-maven-artifact-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/2.0.2/maven-artifact-2.0.2.pom;name=maven-0123d59d;downloadfilename=maven-0123d59d-maven-artifact-2.0.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/2.2.1/maven-artifact-2.2.1.pom;name=maven-f658a628;downloadfilename=maven-f658a628-maven-artifact-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/3.0/maven-artifact-3.0.jar;name=maven-759079b9;downloadfilename=maven-759079b9-maven-artifact-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/3.0/maven-artifact-3.0.pom;name=maven-c56a0dbd;downloadfilename=maven-c56a0dbd-maven-artifact-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/3.1.0/maven-artifact-3.1.0.jar;name=maven-7f8a8ca4;downloadfilename=maven-7f8a8ca4-maven-artifact-3.1.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/3.1.0/maven-artifact-3.1.0.pom;name=maven-4f08433f;downloadfilename=maven-4f08433f-maven-artifact-3.1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/3.2.5/maven-artifact-3.2.5.pom;name=maven-4e7f1161;downloadfilename=maven-4e7f1161-maven-artifact-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/3.5.2/maven-artifact-3.5.2.jar;name=maven-c636e3ee;downloadfilename=maven-c636e3ee-maven-artifact-3.5.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-artifact/3.5.2/maven-artifact-3.5.2.pom;name=maven-f0c0b99d;downloadfilename=maven-f0c0b99d-maven-artifact-3.5.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-compat/3.0-alpha-2/maven-compat-3.0-alpha-2.jar;name=maven-85500348;downloadfilename=maven-85500348-maven-compat-3.0-alpha-2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-compat/3.0-alpha-2/maven-compat-3.0-alpha-2.pom;name=maven-4196effc;downloadfilename=maven-4196effc-maven-compat-3.0-alpha-2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-compat/3.0/maven-compat-3.0.jar;name=maven-3b8ad557;downloadfilename=maven-3b8ad557-maven-compat-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-compat/3.0/maven-compat-3.0.pom;name=maven-612a1751;downloadfilename=maven-612a1751-maven-compat-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-core/2.2.1/maven-core-2.2.1.pom;name=maven-5cc81603;downloadfilename=maven-5cc81603-maven-core-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-core/3.0/maven-core-3.0.jar;name=maven-ba03294e;downloadfilename=maven-ba03294e-maven-core-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-core/3.0/maven-core-3.0.pom;name=maven-f70e12eb;downloadfilename=maven-f70e12eb-maven-core-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-core/3.2.5/maven-core-3.2.5.jar;name=maven-4f1a0af8;downloadfilename=maven-4f1a0af8-maven-core-3.2.5.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-core/3.2.5/maven-core-3.2.5.pom;name=maven-88ffe6ab;downloadfilename=maven-88ffe6ab-maven-core-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-error-diagnostics/2.2.1/maven-error-diagnostics-2.2.1.pom;name=maven-228367b7;downloadfilename=maven-228367b7-maven-error-diagnostics-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model-builder/3.0/maven-model-builder-3.0.jar;name=maven-1c98a4ec;downloadfilename=maven-1c98a4ec-maven-model-builder-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model-builder/3.0/maven-model-builder-3.0.pom;name=maven-c1413ace;downloadfilename=maven-c1413ace-maven-model-builder-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model-builder/3.2.5/maven-model-builder-3.2.5.jar;name=maven-cc532126;downloadfilename=maven-cc532126-maven-model-builder-3.2.5.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model-builder/3.2.5/maven-model-builder-3.2.5.pom;name=maven-ebf1341d;downloadfilename=maven-ebf1341d-maven-model-builder-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/2.0.10/maven-model-2.0.10.pom;name=maven-34f99125;downloadfilename=maven-34f99125-maven-model-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/2.2.1/maven-model-2.2.1.pom;name=maven-62dd8e35;downloadfilename=maven-62dd8e35-maven-model-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.0-alpha-2/maven-model-3.0-alpha-2.pom;name=maven-ed2b61e1;downloadfilename=maven-ed2b61e1-maven-model-3.0-alpha-2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.0/maven-model-3.0.jar;name=maven-27e426d7;downloadfilename=maven-27e426d7-maven-model-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.0/maven-model-3.0.pom;name=maven-3d6fdeb7;downloadfilename=maven-3d6fdeb7-maven-model-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.1.0/maven-model-3.1.0.jar;name=maven-f9f7ad63;downloadfilename=maven-f9f7ad63-maven-model-3.1.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.1.0/maven-model-3.1.0.pom;name=maven-f99770a4;downloadfilename=maven-f99770a4-maven-model-3.1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.2.5/maven-model-3.2.5.pom;name=maven-b789b821;downloadfilename=maven-b789b821-maven-model-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.5.2/maven-model-3.5.2.jar;name=maven-e2978746;downloadfilename=maven-e2978746-maven-model-3.5.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-model/3.5.2/maven-model-3.5.2.pom;name=maven-c7eda34c;downloadfilename=maven-c7eda34c-maven-model-3.5.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-monitor/2.2.1/maven-monitor-2.2.1.pom;name=maven-bc962d48;downloadfilename=maven-bc962d48-maven-monitor-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/10/maven-parent-10.pom;name=maven-81fe14cb;downloadfilename=maven-81fe14cb-maven-parent-10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/11/maven-parent-11.pom;name=maven-7450c333;downloadfilename=maven-7450c333-maven-parent-11.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/15/maven-parent-15.pom;name=maven-e25770d5;downloadfilename=maven-e25770d5-maven-parent-15.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/16/maven-parent-16.pom;name=maven-70cef83d;downloadfilename=maven-70cef83d-maven-parent-16.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/19/maven-parent-19.pom;name=maven-0c5a9770;downloadfilename=maven-0c5a9770-maven-parent-19.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/21/maven-parent-21.pom;name=maven-fc45af89;downloadfilename=maven-fc45af89-maven-parent-21.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/22/maven-parent-22.pom;name=maven-165a4097;downloadfilename=maven-165a4097-maven-parent-22.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/23/maven-parent-23.pom;name=maven-5425501e;downloadfilename=maven-5425501e-maven-parent-23.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/24/maven-parent-24.pom;name=maven-c7484a8a;downloadfilename=maven-c7484a8a-maven-parent-24.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/25/maven-parent-25.pom;name=maven-3e661467;downloadfilename=maven-3e661467-maven-parent-25.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/26/maven-parent-26.pom;name=maven-ca103033;downloadfilename=maven-ca103033-maven-parent-26.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/27/maven-parent-27.pom;name=maven-56987ec4;downloadfilename=maven-56987ec4-maven-parent-27.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/30/maven-parent-30.pom;name=maven-70709ad6;downloadfilename=maven-70709ad6-maven-parent-30.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/31/maven-parent-31.pom;name=maven-42fde763;downloadfilename=maven-42fde763-maven-parent-31.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/33/maven-parent-33.pom;name=maven-3856e3fc;downloadfilename=maven-3856e3fc-maven-parent-33.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/34/maven-parent-34.pom;name=maven-1a8faf7a;downloadfilename=maven-1a8faf7a-maven-parent-34.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/35/maven-parent-35.pom;name=maven-d2edd407;downloadfilename=maven-d2edd407-maven-parent-35.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/36/maven-parent-36.pom;name=maven-fcc3ab64;downloadfilename=maven-fcc3ab64-maven-parent-36.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/37/maven-parent-37.pom;name=maven-bcf37003;downloadfilename=maven-bcf37003-maven-parent-37.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/39/maven-parent-39.pom;name=maven-cfe4820a;downloadfilename=maven-cfe4820a-maven-parent-39.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/5/maven-parent-5.pom;name=maven-5d7c2a22;downloadfilename=maven-5d7c2a22-maven-parent-5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/7/maven-parent-7.pom;name=maven-54adf657;downloadfilename=maven-54adf657-maven-parent-7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/8/maven-parent-8.pom;name=maven-3cb6712f;downloadfilename=maven-3cb6712f-maven-parent-8.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-parent/9/maven-parent-9.pom;name=maven-8e705487;downloadfilename=maven-8e705487-maven-parent-9.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/2.0.10/maven-plugin-api-2.0.10.pom;name=maven-16b9eca3;downloadfilename=maven-16b9eca3-maven-plugin-api-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/2.0.6/maven-plugin-api-2.0.6.pom;name=maven-e5886cbf;downloadfilename=maven-e5886cbf-maven-plugin-api-2.0.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/2.2.1/maven-plugin-api-2.2.1.pom;name=maven-c10d0460;downloadfilename=maven-c10d0460-maven-plugin-api-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/3.0/maven-plugin-api-3.0.jar;name=maven-f5ecc6ea;downloadfilename=maven-f5ecc6ea-maven-plugin-api-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/3.0/maven-plugin-api-3.0.pom;name=maven-8a722af2;downloadfilename=maven-8a722af2-maven-plugin-api-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/3.1.0/maven-plugin-api-3.1.0.jar;name=maven-c6e74368;downloadfilename=maven-c6e74368-maven-plugin-api-3.1.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/3.1.0/maven-plugin-api-3.1.0.pom;name=maven-ce628c34;downloadfilename=maven-ce628c34-maven-plugin-api-3.1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/3.2.5/maven-plugin-api-3.2.5.pom;name=maven-2c3ba62e;downloadfilename=maven-2c3ba62e-maven-plugin-api-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/3.5.2/maven-plugin-api-3.5.2.jar;name=maven-3a569e42;downloadfilename=maven-3a569e42-maven-plugin-api-3.5.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-api/3.5.2/maven-plugin-api-3.5.2.pom;name=maven-fcb2c337;downloadfilename=maven-fcb2c337-maven-plugin-api-3.5.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-descriptor/2.2.1/maven-plugin-descriptor-2.2.1.pom;name=maven-d4ef608f;downloadfilename=maven-d4ef608f-maven-plugin-descriptor-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-parameter-documenter/2.2.1/maven-plugin-parameter-documenter-2.2.1.pom;name=maven-902b0160;downloadfilename=maven-902b0160-maven-plugin-parameter-documenter-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-registry/2.0.10/maven-plugin-registry-2.0.10.jar;name=maven-3b826658;downloadfilename=maven-3b826658-maven-plugin-registry-2.0.10.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-registry/2.0.10/maven-plugin-registry-2.0.10.pom;name=maven-b0837106;downloadfilename=maven-b0837106-maven-plugin-registry-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-plugin-registry/2.2.1/maven-plugin-registry-2.2.1.pom;name=maven-3db15325;downloadfilename=maven-3db15325-maven-plugin-registry-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-profile/2.0.10/maven-profile-2.0.10.jar;name=maven-05225ac6;downloadfilename=maven-05225ac6-maven-profile-2.0.10.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-profile/2.0.10/maven-profile-2.0.10.pom;name=maven-4cc88ebd;downloadfilename=maven-4cc88ebd-maven-profile-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-profile/2.2.1/maven-profile-2.2.1.pom;name=maven-d125b3ad;downloadfilename=maven-d125b3ad-maven-profile-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-project-builder/3.0-alpha-2/maven-project-builder-3.0-alpha-2.jar;name=maven-f3905cb8;downloadfilename=maven-f3905cb8-maven-project-builder-3.0-alpha-2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-project-builder/3.0-alpha-2/maven-project-builder-3.0-alpha-2.pom;name=maven-392f9bcc;downloadfilename=maven-392f9bcc-maven-project-builder-3.0-alpha-2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-project/2.0.10/maven-project-2.0.10.jar;name=maven-0d858567;downloadfilename=maven-0d858567-maven-project-2.0.10.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-project/2.0.10/maven-project-2.0.10.pom;name=maven-6abe00c1;downloadfilename=maven-6abe00c1-maven-project-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-project/2.2.1/maven-project-2.2.1.pom;name=maven-34af0bae;downloadfilename=maven-34af0bae-maven-project-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-project/3.0-alpha-2/maven-project-3.0-alpha-2.jar;name=maven-0b76d820;downloadfilename=maven-0b76d820-maven-project-3.0-alpha-2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-project/3.0-alpha-2/maven-project-3.0-alpha-2.pom;name=maven-24477230;downloadfilename=maven-24477230-maven-project-3.0-alpha-2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-repository-metadata/2.0.10/maven-repository-metadata-2.0.10.pom;name=maven-e4fe2fcb;downloadfilename=maven-e4fe2fcb-maven-repository-metadata-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-repository-metadata/2.0.2/maven-repository-metadata-2.0.2.pom;name=maven-4dd5ff83;downloadfilename=maven-4dd5ff83-maven-repository-metadata-2.0.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-repository-metadata/2.2.1/maven-repository-metadata-2.2.1.pom;name=maven-9dad0f56;downloadfilename=maven-9dad0f56-maven-repository-metadata-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-repository-metadata/3.0/maven-repository-metadata-3.0.jar;name=maven-c938e4d8;downloadfilename=maven-c938e4d8-maven-repository-metadata-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-repository-metadata/3.0/maven-repository-metadata-3.0.pom;name=maven-8d9ce34e;downloadfilename=maven-8d9ce34e-maven-repository-metadata-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-repository-metadata/3.2.5/maven-repository-metadata-3.2.5.jar;name=maven-62b517b7;downloadfilename=maven-62b517b7-maven-repository-metadata-3.2.5.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-repository-metadata/3.2.5/maven-repository-metadata-3.2.5.pom;name=maven-171c98a1;downloadfilename=maven-171c98a1-maven-repository-metadata-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings-builder/3.0.4/maven-settings-builder-3.0.4.jar;name=maven-a38a54ec;downloadfilename=maven-a38a54ec-maven-settings-builder-3.0.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings-builder/3.0.4/maven-settings-builder-3.0.4.pom;name=maven-3e0b3f60;downloadfilename=maven-3e0b3f60-maven-settings-builder-3.0.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings-builder/3.0/maven-settings-builder-3.0.jar;name=maven-e17e706c;downloadfilename=maven-e17e706c-maven-settings-builder-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings-builder/3.0/maven-settings-builder-3.0.pom;name=maven-1e707086;downloadfilename=maven-1e707086-maven-settings-builder-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings-builder/3.2.5/maven-settings-builder-3.2.5.jar;name=maven-9c5a014c;downloadfilename=maven-9c5a014c-maven-settings-builder-3.2.5.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings-builder/3.2.5/maven-settings-builder-3.2.5.pom;name=maven-c1837d66;downloadfilename=maven-c1837d66-maven-settings-builder-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/2.0.10/maven-settings-2.0.10.pom;name=maven-97d86870;downloadfilename=maven-97d86870-maven-settings-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/2.2.1/maven-settings-2.2.1.pom;name=maven-0d25a88a;downloadfilename=maven-0d25a88a-maven-settings-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/3.0.4/maven-settings-3.0.4.jar;name=maven-3e3df17f;downloadfilename=maven-3e3df17f-maven-settings-3.0.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/3.0.4/maven-settings-3.0.4.pom;name=maven-beedffd7;downloadfilename=maven-beedffd7-maven-settings-3.0.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/3.0/maven-settings-3.0.jar;name=maven-3b1a46b4;downloadfilename=maven-3b1a46b4-maven-settings-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/3.0/maven-settings-3.0.pom;name=maven-2340855d;downloadfilename=maven-2340855d-maven-settings-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/3.2.5/maven-settings-3.2.5.jar;name=maven-1874d4ee;downloadfilename=maven-1874d4ee-maven-settings-3.2.5.jar \
           https://repo1.maven.org/maven2/org/apache/maven/maven-settings/3.2.5/maven-settings-3.2.5.pom;name=maven-24456495;downloadfilename=maven-24456495-maven-settings-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/2.0.10/maven-2.0.10.pom;name=maven-f86f3ea9;downloadfilename=maven-f86f3ea9-maven-2.0.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/2.0.2/maven-2.0.2.pom;name=maven-1eb80693;downloadfilename=maven-1eb80693-maven-2.0.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/2.0.6/maven-2.0.6.pom;name=maven-f5755c01;downloadfilename=maven-f5755c01-maven-2.0.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/2.2.1/maven-2.2.1.pom;name=maven-d135cff9;downloadfilename=maven-d135cff9-maven-2.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/3.0-alpha-2/maven-3.0-alpha-2.pom;name=maven-4c2f8341;downloadfilename=maven-4c2f8341-maven-3.0-alpha-2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/3.0.4/maven-3.0.4.pom;name=maven-4d223e01;downloadfilename=maven-4d223e01-maven-3.0.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/3.0/maven-3.0.pom;name=maven-28fc6372;downloadfilename=maven-28fc6372-maven-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/3.1.0/maven-3.1.0.pom;name=maven-08b93530;downloadfilename=maven-08b93530-maven-3.1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/3.2.5/maven-3.2.5.pom;name=maven-75f8135d;downloadfilename=maven-75f8135d-maven-3.2.5.pom \
           https://repo1.maven.org/maven2/org/apache/maven/maven/3.5.2/maven-3.5.2.pom;name=maven-f4c01881;downloadfilename=maven-f4c01881-maven-3.5.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-assembly-plugin/3.6.0/maven-assembly-plugin-3.6.0.jar;name=maven-53c887c0;downloadfilename=maven-53c887c0-maven-assembly-plugin-3.6.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-assembly-plugin/3.6.0/maven-assembly-plugin-3.6.0.pom;name=maven-b8bcf4a4;downloadfilename=maven-b8bcf4a4-maven-assembly-plugin-3.6.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-checkstyle-plugin/3.1.0/maven-checkstyle-plugin-3.1.0.jar;name=maven-dfa9e8a8;downloadfilename=maven-dfa9e8a8-maven-checkstyle-plugin-3.1.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-checkstyle-plugin/3.1.0/maven-checkstyle-plugin-3.1.0.pom;name=maven-e65f5082;downloadfilename=maven-e65f5082-maven-checkstyle-plugin-3.1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-clean-plugin/3.2.0/maven-clean-plugin-3.2.0.jar;name=maven-b657bef2;downloadfilename=maven-b657bef2-maven-clean-plugin-3.2.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-clean-plugin/3.2.0/maven-clean-plugin-3.2.0.pom;name=maven-5b25a527;downloadfilename=maven-5b25a527-maven-clean-plugin-3.2.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-compiler-plugin/3.8.1/maven-compiler-plugin-3.8.1.jar;name=maven-d1473194;downloadfilename=maven-d1473194-maven-compiler-plugin-3.8.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-compiler-plugin/3.8.1/maven-compiler-plugin-3.8.1.pom;name=maven-9c50ff65;downloadfilename=maven-9c50ff65-maven-compiler-plugin-3.8.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-jar-plugin/3.2.0/maven-jar-plugin-3.2.0.jar;name=maven-200dbc56;downloadfilename=maven-200dbc56-maven-jar-plugin-3.2.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-jar-plugin/3.2.0/maven-jar-plugin-3.2.0.pom;name=maven-a6e03919;downloadfilename=maven-a6e03919-maven-jar-plugin-3.2.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-plugins/33/maven-plugins-33.pom;name=maven-5db02c6f;downloadfilename=maven-5db02c6f-maven-plugins-33.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-plugins/34/maven-plugins-34.pom;name=maven-83e11813;downloadfilename=maven-83e11813-maven-plugins-34.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-plugins/35/maven-plugins-35.pom;name=maven-42d759c5;downloadfilename=maven-42d759c5-maven-plugins-35.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-plugins/39/maven-plugins-39.pom;name=maven-18085afb;downloadfilename=maven-18085afb-maven-plugins-39.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-pmd-plugin/3.13.0/maven-pmd-plugin-3.13.0.jar;name=maven-371450ef;downloadfilename=maven-371450ef-maven-pmd-plugin-3.13.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-pmd-plugin/3.13.0/maven-pmd-plugin-3.13.0.pom;name=maven-0069b6ee;downloadfilename=maven-0069b6ee-maven-pmd-plugin-3.13.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-resources-plugin/3.3.1/maven-resources-plugin-3.3.1.jar;name=maven-eb4069c7;downloadfilename=maven-eb4069c7-maven-resources-plugin-3.3.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-resources-plugin/3.3.1/maven-resources-plugin-3.3.1.pom;name=maven-3269d0a6;downloadfilename=maven-3269d0a6-maven-resources-plugin-3.3.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-shade-plugin/3.2.2/maven-shade-plugin-3.2.2.jar;name=maven-2a408c7d;downloadfilename=maven-2a408c7d-maven-shade-plugin-3.2.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-shade-plugin/3.2.2/maven-shade-plugin-3.2.2.pom;name=maven-573f8848;downloadfilename=maven-573f8848-maven-shade-plugin-3.2.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-surefire-plugin/3.0.0-M7/maven-surefire-plugin-3.0.0-M7.jar;name=maven-e8e877b3;downloadfilename=maven-e8e877b3-maven-surefire-plugin-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/plugins/maven-surefire-plugin/3.0.0-M7/maven-surefire-plugin-3.0.0-M7.pom;name=maven-953c1cc1;downloadfilename=maven-953c1cc1-maven-surefire-plugin-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-api/3.0/maven-reporting-api-3.0.jar;name=maven-498949e5;downloadfilename=maven-498949e5-maven-reporting-api-3.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-api/3.0/maven-reporting-api-3.0.pom;name=maven-efaa4fc4;downloadfilename=maven-efaa4fc4-maven-reporting-api-3.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-impl/2.1/maven-reporting-impl-2.1.jar;name=maven-20185834;downloadfilename=maven-20185834-maven-reporting-impl-2.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-impl/2.1/maven-reporting-impl-2.1.pom;name=maven-933856ec;downloadfilename=maven-933856ec-maven-reporting-impl-2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-impl/2.3/maven-reporting-impl-2.3.jar;name=maven-5aac43c5;downloadfilename=maven-5aac43c5-maven-reporting-impl-2.3.jar \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-impl/2.3/maven-reporting-impl-2.3.pom;name=maven-b7f6accd;downloadfilename=maven-b7f6accd-maven-reporting-impl-2.3.pom \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-impl/3.0.0/maven-reporting-impl-3.0.0.jar;name=maven-721ce27b;downloadfilename=maven-721ce27b-maven-reporting-impl-3.0.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/reporting/maven-reporting-impl/3.0.0/maven-reporting-impl-3.0.0.pom;name=maven-b67e22d7;downloadfilename=maven-b67e22d7-maven-reporting-impl-3.0.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/file-management/1.2.1/file-management-1.2.1.jar;name=maven-00947889;downloadfilename=maven-00947889-file-management-1.2.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/file-management/1.2.1/file-management-1.2.1.pom;name=maven-156a09e2;downloadfilename=maven-156a09e2-file-management-1.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/file-management/3.0.0/file-management-3.0.0.jar;name=maven-a37db9f4;downloadfilename=maven-a37db9f4-file-management-3.0.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/file-management/3.0.0/file-management-3.0.0.pom;name=maven-0ad8749b;downloadfilename=maven-0ad8749b-file-management-3.0.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-artifact-transfer/0.10.0/maven-artifact-transfer-0.10.0.jar;name=maven-6f919f97;downloadfilename=maven-6f919f97-maven-artifact-transfer-0.10.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-artifact-transfer/0.10.0/maven-artifact-transfer-0.10.0.pom;name=maven-b78766b1;downloadfilename=maven-b78766b1-maven-artifact-transfer-0.10.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-artifact-transfer/0.12.0/maven-artifact-transfer-0.12.0.jar;name=maven-9db171bd;downloadfilename=maven-9db171bd-maven-artifact-transfer-0.12.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-artifact-transfer/0.12.0/maven-artifact-transfer-0.12.0.pom;name=maven-3a7cf86d;downloadfilename=maven-3a7cf86d-maven-artifact-transfer-0.12.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-common-artifact-filters/3.0.1/maven-common-artifact-filters-3.0.1.jar;name=maven-b291bd2d;downloadfilename=maven-b291bd2d-maven-common-artifact-filters-3.0.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-common-artifact-filters/3.0.1/maven-common-artifact-filters-3.0.1.pom;name=maven-0adc76db;downloadfilename=maven-0adc76db-maven-common-artifact-filters-3.0.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-common-artifact-filters/3.1.1/maven-common-artifact-filters-3.1.1.jar;name=maven-4a8eea76;downloadfilename=maven-4a8eea76-maven-common-artifact-filters-3.1.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-common-artifact-filters/3.1.1/maven-common-artifact-filters-3.1.1.pom;name=maven-5498d020;downloadfilename=maven-5498d020-maven-common-artifact-filters-3.1.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-common-artifact-filters/3.3.2/maven-common-artifact-filters-3.3.2.jar;name=maven-2be8b810;downloadfilename=maven-2be8b810-maven-common-artifact-filters-3.3.2.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-common-artifact-filters/3.3.2/maven-common-artifact-filters-3.3.2.pom;name=maven-21467784;downloadfilename=maven-21467784-maven-common-artifact-filters-3.3.2.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-dependency-tree/3.0.1/maven-dependency-tree-3.0.1.jar;name=maven-c7d0968a;downloadfilename=maven-c7d0968a-maven-dependency-tree-3.0.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-dependency-tree/3.0.1/maven-dependency-tree-3.0.1.pom;name=maven-c3fea9f8;downloadfilename=maven-c3fea9f8-maven-dependency-tree-3.0.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-filtering/3.3.1/maven-filtering-3.3.1.jar;name=maven-b1266318;downloadfilename=maven-b1266318-maven-filtering-3.3.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-filtering/3.3.1/maven-filtering-3.3.1.pom;name=maven-a1d90278;downloadfilename=maven-a1d90278-maven-filtering-3.3.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/10/maven-shared-components-10.pom;name=maven-833aa624;downloadfilename=maven-833aa624-maven-shared-components-10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/15/maven-shared-components-15.pom;name=maven-6a58eb24;downloadfilename=maven-6a58eb24-maven-shared-components-15.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/18/maven-shared-components-18.pom;name=maven-a1d54fb8;downloadfilename=maven-a1d54fb8-maven-shared-components-18.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/19/maven-shared-components-19.pom;name=maven-d8240826;downloadfilename=maven-d8240826-maven-shared-components-19.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/20/maven-shared-components-20.pom;name=maven-3dcc49b7;downloadfilename=maven-3dcc49b7-maven-shared-components-20.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/21/maven-shared-components-21.pom;name=maven-eedad42e;downloadfilename=maven-eedad42e-maven-shared-components-21.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/22/maven-shared-components-22.pom;name=maven-754543ce;downloadfilename=maven-754543ce-maven-shared-components-22.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/30/maven-shared-components-30.pom;name=maven-ad9df3b7;downloadfilename=maven-ad9df3b7-maven-shared-components-30.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/31/maven-shared-components-31.pom;name=maven-d81a80d2;downloadfilename=maven-d81a80d2-maven-shared-components-31.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/33/maven-shared-components-33.pom;name=maven-f43ff6fe;downloadfilename=maven-f43ff6fe-maven-shared-components-33.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/34/maven-shared-components-34.pom;name=maven-64d0edb5;downloadfilename=maven-64d0edb5-maven-shared-components-34.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/36/maven-shared-components-36.pom;name=maven-ec8e973e;downloadfilename=maven-ec8e973e-maven-shared-components-36.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/37/maven-shared-components-37.pom;name=maven-72ab6f7e;downloadfilename=maven-72ab6f7e-maven-shared-components-37.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/39/maven-shared-components-39.pom;name=maven-17e81388;downloadfilename=maven-17e81388-maven-shared-components-39.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-components/8/maven-shared-components-8.pom;name=maven-a8d03f96;downloadfilename=maven-a8d03f96-maven-shared-components-8.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-incremental/1.1/maven-shared-incremental-1.1.jar;name=maven-61988e54;downloadfilename=maven-61988e54-maven-shared-incremental-1.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-incremental/1.1/maven-shared-incremental-1.1.pom;name=maven-f21d19eb;downloadfilename=maven-f21d19eb-maven-shared-incremental-1.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-io/1.1/maven-shared-io-1.1.jar;name=maven-10c0b971;downloadfilename=maven-10c0b971-maven-shared-io-1.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-io/1.1/maven-shared-io-1.1.pom;name=maven-ce42b015;downloadfilename=maven-ce42b015-maven-shared-io-1.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-io/3.0.0/maven-shared-io-3.0.0.jar;name=maven-7f9d12b2;downloadfilename=maven-7f9d12b2-maven-shared-io-3.0.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-io/3.0.0/maven-shared-io-3.0.0.pom;name=maven-028d0299;downloadfilename=maven-028d0299-maven-shared-io-3.0.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/0.1/maven-shared-utils-0.1.pom;name=maven-9ecb36b0;downloadfilename=maven-9ecb36b0-maven-shared-utils-0.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/0.6/maven-shared-utils-0.6.jar;name=maven-01325a77;downloadfilename=maven-01325a77-maven-shared-utils-0.6.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/0.6/maven-shared-utils-0.6.pom;name=maven-67dd52fe;downloadfilename=maven-67dd52fe-maven-shared-utils-0.6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.0.0/maven-shared-utils-3.0.0.jar;name=maven-0796ca76;downloadfilename=maven-0796ca76-maven-shared-utils-3.0.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.0.0/maven-shared-utils-3.0.0.pom;name=maven-948e8e11;downloadfilename=maven-948e8e11-maven-shared-utils-3.0.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.1.0/maven-shared-utils-3.1.0.jar;name=maven-88e5334c;downloadfilename=maven-88e5334c-maven-shared-utils-3.1.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.1.0/maven-shared-utils-3.1.0.pom;name=maven-68f9fdef;downloadfilename=maven-68f9fdef-maven-shared-utils-3.1.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.2.0/maven-shared-utils-3.2.0.jar;name=maven-d62150f8;downloadfilename=maven-d62150f8-maven-shared-utils-3.2.0.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.2.0/maven-shared-utils-3.2.0.pom;name=maven-06a9d671;downloadfilename=maven-06a9d671-maven-shared-utils-3.2.0.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.2.1/maven-shared-utils-3.2.1.jar;name=maven-3ba9c619;downloadfilename=maven-3ba9c619-maven-shared-utils-3.2.1.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.2.1/maven-shared-utils-3.2.1.pom;name=maven-ebfec969;downloadfilename=maven-ebfec969-maven-shared-utils-3.2.1.pom \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.3.4/maven-shared-utils-3.3.4.jar;name=maven-7925d9c5;downloadfilename=maven-7925d9c5-maven-shared-utils-3.3.4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/shared/maven-shared-utils/3.3.4/maven-shared-utils-3.3.4.pom;name=maven-bf83482d;downloadfilename=maven-bf83482d-maven-shared-utils-3.3.4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/maven-surefire-common/3.0.0-M7/maven-surefire-common-3.0.0-M7.jar;name=maven-11a5be29;downloadfilename=maven-11a5be29-maven-surefire-common-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/maven-surefire-common/3.0.0-M7/maven-surefire-common-3.0.0-M7.pom;name=maven-ee49a814;downloadfilename=maven-ee49a814-maven-surefire-common-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-api/3.0.0-M7/surefire-api-3.0.0-M7.jar;name=maven-5f8907de;downloadfilename=maven-5f8907de-surefire-api-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-api/3.0.0-M7/surefire-api-3.0.0-M7.pom;name=maven-ff663f03;downloadfilename=maven-ff663f03-surefire-api-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-booter/3.0.0-M7/surefire-booter-3.0.0-M7.jar;name=maven-d0a921a9;downloadfilename=maven-d0a921a9-surefire-booter-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-booter/3.0.0-M7/surefire-booter-3.0.0-M7.pom;name=maven-92887947;downloadfilename=maven-92887947-surefire-booter-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-extensions-api/3.0.0-M7/surefire-extensions-api-3.0.0-M7.jar;name=maven-a2b035e8;downloadfilename=maven-a2b035e8-surefire-extensions-api-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-extensions-api/3.0.0-M7/surefire-extensions-api-3.0.0-M7.pom;name=maven-33c3e9c5;downloadfilename=maven-33c3e9c5-surefire-extensions-api-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-extensions-spi/3.0.0-M7/surefire-extensions-spi-3.0.0-M7.jar;name=maven-84a14184;downloadfilename=maven-84a14184-surefire-extensions-spi-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-extensions-spi/3.0.0-M7/surefire-extensions-spi-3.0.0-M7.pom;name=maven-6696ca2b;downloadfilename=maven-6696ca2b-surefire-extensions-spi-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-logger-api/3.0.0-M7/surefire-logger-api-3.0.0-M7.jar;name=maven-3b071ce1;downloadfilename=maven-3b071ce1-surefire-logger-api-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-logger-api/3.0.0-M7/surefire-logger-api-3.0.0-M7.pom;name=maven-b37e7aee;downloadfilename=maven-b37e7aee-surefire-logger-api-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-shared-utils/3.0.0-M7/surefire-shared-utils-3.0.0-M7.jar;name=maven-7afa3208;downloadfilename=maven-7afa3208-surefire-shared-utils-3.0.0-M7.jar \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire-shared-utils/3.0.0-M7/surefire-shared-utils-3.0.0-M7.pom;name=maven-aa65579e;downloadfilename=maven-aa65579e-surefire-shared-utils-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/surefire/surefire/3.0.0-M7/surefire-3.0.0-M7.pom;name=maven-aa1db6d9;downloadfilename=maven-aa1db6d9-surefire-3.0.0-M7.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon-provider-api/1.0-alpha-6/wagon-provider-api-1.0-alpha-6.jar;name=maven-a1e299e4;downloadfilename=maven-a1e299e4-wagon-provider-api-1.0-alpha-6.jar \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon-provider-api/1.0-alpha-6/wagon-provider-api-1.0-alpha-6.pom;name=maven-0a752e52;downloadfilename=maven-0a752e52-wagon-provider-api-1.0-alpha-6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon-provider-api/1.0-beta-4/wagon-provider-api-1.0-beta-4.jar;name=maven-6a825695;downloadfilename=maven-6a825695-wagon-provider-api-1.0-beta-4.jar \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon-provider-api/1.0-beta-4/wagon-provider-api-1.0-beta-4.pom;name=maven-17393316;downloadfilename=maven-17393316-wagon-provider-api-1.0-beta-4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon-provider-api/1.0-beta-6/wagon-provider-api-1.0-beta-6.pom;name=maven-85c3c884;downloadfilename=maven-85c3c884-wagon-provider-api-1.0-beta-6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon-provider-api/2.10/wagon-provider-api-2.10.jar;name=maven-930b2e40;downloadfilename=maven-930b2e40-wagon-provider-api-2.10.jar \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon-provider-api/2.10/wagon-provider-api-2.10.pom;name=maven-7296cc65;downloadfilename=maven-7296cc65-wagon-provider-api-2.10.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon/1.0-alpha-6/wagon-1.0-alpha-6.pom;name=maven-36632b9c;downloadfilename=maven-36632b9c-wagon-1.0-alpha-6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon/1.0-beta-4/wagon-1.0-beta-4.pom;name=maven-6c35daab;downloadfilename=maven-6c35daab-wagon-1.0-beta-4.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon/1.0-beta-6/wagon-1.0-beta-6.pom;name=maven-025caec7;downloadfilename=maven-025caec7-wagon-1.0-beta-6.pom \
           https://repo1.maven.org/maven2/org/apache/maven/wagon/wagon/2.10/wagon-2.10.pom;name=maven-82beff34;downloadfilename=maven-82beff34-wagon-2.10.pom \
           https://repo1.maven.org/maven2/org/apache/struts/struts-core/1.3.8/struts-core-1.3.8.jar;name=maven-a7881710;downloadfilename=maven-a7881710-struts-core-1.3.8.jar \
           https://repo1.maven.org/maven2/org/apache/struts/struts-core/1.3.8/struts-core-1.3.8.pom;name=maven-9751850b;downloadfilename=maven-9751850b-struts-core-1.3.8.pom \
           https://repo1.maven.org/maven2/org/apache/struts/struts-master/4/struts-master-4.pom;name=maven-7a9ee244;downloadfilename=maven-7a9ee244-struts-master-4.pom \
           https://repo1.maven.org/maven2/org/apache/struts/struts-parent/1.3.8/struts-parent-1.3.8.pom;name=maven-e6137fdb;downloadfilename=maven-e6137fdb-struts-parent-1.3.8.pom \
           https://repo1.maven.org/maven2/org/apache/struts/struts-taglib/1.3.8/struts-taglib-1.3.8.jar;name=maven-0b54adf3;downloadfilename=maven-0b54adf3-struts-taglib-1.3.8.jar \
           https://repo1.maven.org/maven2/org/apache/struts/struts-taglib/1.3.8/struts-taglib-1.3.8.pom;name=maven-93349fdf;downloadfilename=maven-93349fdf-struts-taglib-1.3.8.pom \
           https://repo1.maven.org/maven2/org/apache/struts/struts-tiles/1.3.8/struts-tiles-1.3.8.jar;name=maven-3d66e617;downloadfilename=maven-3d66e617-struts-tiles-1.3.8.jar \
           https://repo1.maven.org/maven2/org/apache/struts/struts-tiles/1.3.8/struts-tiles-1.3.8.pom;name=maven-d678f338;downloadfilename=maven-d678f338-struts-tiles-1.3.8.pom \
           https://repo1.maven.org/maven2/org/apache/velocity/velocity-tools/2.0/velocity-tools-2.0.jar;name=maven-b174eb36;downloadfilename=maven-b174eb36-velocity-tools-2.0.jar \
           https://repo1.maven.org/maven2/org/apache/velocity/velocity-tools/2.0/velocity-tools-2.0.pom;name=maven-b12f13ab;downloadfilename=maven-b12f13ab-velocity-tools-2.0.pom \
           https://repo1.maven.org/maven2/org/apache/velocity/velocity/1.5/velocity-1.5.jar;name=maven-e06403f9;downloadfilename=maven-e06403f9-velocity-1.5.jar \
           https://repo1.maven.org/maven2/org/apache/velocity/velocity/1.5/velocity-1.5.pom;name=maven-de893ceb;downloadfilename=maven-de893ceb-velocity-1.5.pom \
           https://repo1.maven.org/maven2/org/apache/velocity/velocity/1.6.2/velocity-1.6.2.pom;name=maven-f663422e;downloadfilename=maven-f663422e-velocity-1.6.2.pom \
           https://repo1.maven.org/maven2/org/apache/velocity/velocity/1.7/velocity-1.7.jar;name=maven-ec92dae8;downloadfilename=maven-ec92dae8-velocity-1.7.jar \
           https://repo1.maven.org/maven2/org/apache/velocity/velocity/1.7/velocity-1.7.pom;name=maven-a3f97cea;downloadfilename=maven-a3f97cea-velocity-1.7.pom \
           https://repo1.maven.org/maven2/org/apache/xbean/xbean-reflect/3.4/xbean-reflect-3.4.jar;name=maven-17e0efa1;downloadfilename=maven-17e0efa1-xbean-reflect-3.4.jar \
           https://repo1.maven.org/maven2/org/apache/xbean/xbean-reflect/3.4/xbean-reflect-3.4.pom;name=maven-01c97d42;downloadfilename=maven-01c97d42-xbean-reflect-3.4.pom \
           https://repo1.maven.org/maven2/org/apache/xbean/xbean-reflect/3.7/xbean-reflect-3.7.jar;name=maven-104e5e9b;downloadfilename=maven-104e5e9b-xbean-reflect-3.7.jar \
           https://repo1.maven.org/maven2/org/apache/xbean/xbean-reflect/3.7/xbean-reflect-3.7.pom;name=maven-9795c153;downloadfilename=maven-9795c153-xbean-reflect-3.7.pom \
           https://repo1.maven.org/maven2/org/apache/xbean/xbean/3.4/xbean-3.4.pom;name=maven-56ab9c6c;downloadfilename=maven-56ab9c6c-xbean-3.4.pom \
           https://repo1.maven.org/maven2/org/apache/xbean/xbean/3.7/xbean-3.7.pom;name=maven-ea717132;downloadfilename=maven-ea717132-xbean-3.7.pom \
           https://repo1.maven.org/maven2/org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.jar;name=maven-b509448a;downloadfilename=maven-b509448a-apiguardian-api-1.1.2.jar \
           https://repo1.maven.org/maven2/org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.pom;name=maven-32355081;downloadfilename=maven-32355081-apiguardian-api-1.1.2.pom \
           https://repo1.maven.org/maven2/org/beanshell/beanshell/2.0b4/beanshell-2.0b4.pom;name=maven-0792e581;downloadfilename=maven-0792e581-beanshell-2.0b4.pom \
           https://repo1.maven.org/maven2/org/beanshell/bsh/2.0b4/bsh-2.0b4.jar;name=maven-91395c07;downloadfilename=maven-91395c07-bsh-2.0b4.jar \
           https://repo1.maven.org/maven2/org/beanshell/bsh/2.0b4/bsh-2.0b4.pom;name=maven-9c048fdd;downloadfilename=maven-9c048fdd-bsh-2.0b4.pom \
           https://repo1.maven.org/maven2/org/bouncycastle/bcpkix-jdk15on/1.70/bcpkix-jdk15on-1.70.jar;name=maven-e5b9cb82;downloadfilename=maven-e5b9cb82-bcpkix-jdk15on-1.70.jar \
           https://repo1.maven.org/maven2/org/bouncycastle/bcpkix-jdk15on/1.70/bcpkix-jdk15on-1.70.pom;name=maven-6ea5502b;downloadfilename=maven-6ea5502b-bcpkix-jdk15on-1.70.pom \
           https://repo1.maven.org/maven2/org/bouncycastle/bcprov-jdk15on/1.70/bcprov-jdk15on-1.70.jar;name=maven-8f3c20e3;downloadfilename=maven-8f3c20e3-bcprov-jdk15on-1.70.jar \
           https://repo1.maven.org/maven2/org/bouncycastle/bcprov-jdk15on/1.70/bcprov-jdk15on-1.70.pom;name=maven-6df4b5b7;downloadfilename=maven-6df4b5b7-bcprov-jdk15on-1.70.pom \
           https://repo1.maven.org/maven2/org/bouncycastle/bcutil-jdk15on/1.70/bcutil-jdk15on-1.70.jar;name=maven-52dc5551;downloadfilename=maven-52dc5551-bcutil-jdk15on-1.70.jar \
           https://repo1.maven.org/maven2/org/bouncycastle/bcutil-jdk15on/1.70/bcutil-jdk15on-1.70.pom;name=maven-9ebae71c;downloadfilename=maven-9ebae71c-bcutil-jdk15on-1.70.pom \
           https://repo1.maven.org/maven2/org/checkerframework/checker-qual/2.10.0/checker-qual-2.10.0.jar;name=maven-d261fde2;downloadfilename=maven-d261fde2-checker-qual-2.10.0.jar \
           https://repo1.maven.org/maven2/org/checkerframework/checker-qual/2.10.0/checker-qual-2.10.0.pom;name=maven-246e47e3;downloadfilename=maven-246e47e3-checker-qual-2.10.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/codehaus-parent/4/codehaus-parent-4.pom;name=maven-6b87237d;downloadfilename=maven-6b87237d-codehaus-parent-4.pom \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-ant/3.0.2/groovy-ant-3.0.2-indy.jar;name=maven-a8c71760;downloadfilename=maven-a8c71760-groovy-ant-3.0.2-indy.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-ant/3.0.2/groovy-ant-3.0.2.pom;name=maven-c63fd0a6;downloadfilename=maven-c63fd0a6-groovy-ant-3.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-dateutil/3.0.2/groovy-dateutil-3.0.2-indy.jar;name=maven-54c7764d;downloadfilename=maven-54c7764d-groovy-dateutil-3.0.2-indy.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-dateutil/3.0.2/groovy-dateutil-3.0.2.pom;name=maven-dc79d05a;downloadfilename=maven-dc79d05a-groovy-dateutil-3.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-docgenerator/3.0.2/groovy-docgenerator-3.0.2.jar;name=maven-7009fc7c;downloadfilename=maven-7009fc7c-groovy-docgenerator-3.0.2.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-docgenerator/3.0.2/groovy-docgenerator-3.0.2.pom;name=maven-39ab8834;downloadfilename=maven-39ab8834-groovy-docgenerator-3.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-groovydoc/3.0.2/groovy-groovydoc-3.0.2.jar;name=maven-2c5e42ab;downloadfilename=maven-2c5e42ab-groovy-groovydoc-3.0.2.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-groovydoc/3.0.2/groovy-groovydoc-3.0.2.pom;name=maven-ada5a3c0;downloadfilename=maven-ada5a3c0-groovy-groovydoc-3.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-templates/3.0.2/groovy-templates-3.0.2.jar;name=maven-4f6c0e23;downloadfilename=maven-4f6c0e23-groovy-templates-3.0.2.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-templates/3.0.2/groovy-templates-3.0.2.pom;name=maven-d5129a45;downloadfilename=maven-d5129a45-groovy-templates-3.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-xml/3.0.2/groovy-xml-3.0.2.jar;name=maven-657aca28;downloadfilename=maven-657aca28-groovy-xml-3.0.2.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy-xml/3.0.2/groovy-xml-3.0.2.pom;name=maven-731564fd;downloadfilename=maven-731564fd-groovy-xml-3.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy/3.0.2/groovy-3.0.2-indy.jar;name=maven-5dff3f02;downloadfilename=maven-5dff3f02-groovy-3.0.2-indy.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy/3.0.2/groovy-3.0.2.jar;name=maven-b9bd8b8a;downloadfilename=maven-b9bd8b8a-groovy-3.0.2.jar \
           https://repo1.maven.org/maven2/org/codehaus/groovy/groovy/3.0.2/groovy-3.0.2.pom;name=maven-ba0825d9;downloadfilename=maven-ba0825d9-groovy-3.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/mojo/build-helper-maven-plugin/3.0.0/build-helper-maven-plugin-3.0.0.jar;name=maven-6b7c0c40;downloadfilename=maven-6b7c0c40-build-helper-maven-plugin-3.0.0.jar \
           https://repo1.maven.org/maven2/org/codehaus/mojo/build-helper-maven-plugin/3.0.0/build-helper-maven-plugin-3.0.0.pom;name=maven-11bdb525;downloadfilename=maven-11bdb525-build-helper-maven-plugin-3.0.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/mojo/mojo-parent/40/mojo-parent-40.pom;name=maven-fc648dcd;downloadfilename=maven-fc648dcd-mojo-parent-40.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-archiver/4.2.0/plexus-archiver-4.2.0.pom;name=maven-aa6ce1f1;downloadfilename=maven-aa6ce1f1-plexus-archiver-4.2.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-archiver/4.2.1/plexus-archiver-4.2.1.jar;name=maven-c5bb0a59;downloadfilename=maven-c5bb0a59-plexus-archiver-4.2.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-archiver/4.2.1/plexus-archiver-4.2.1.pom;name=maven-2b1aa2ad;downloadfilename=maven-2b1aa2ad-plexus-archiver-4.2.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-archiver/4.4.0/plexus-archiver-4.4.0.pom;name=maven-01988bc3;downloadfilename=maven-01988bc3-plexus-archiver-4.4.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-archiver/4.7.1/plexus-archiver-4.7.1.jar;name=maven-0147f87b;downloadfilename=maven-0147f87b-plexus-archiver-4.7.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-archiver/4.7.1/plexus-archiver-4.7.1.pom;name=maven-39bf6778;downloadfilename=maven-39bf6778-plexus-archiver-4.7.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/1.2-alpha-7/plexus-classworlds-1.2-alpha-7.pom;name=maven-2a0abfc6;downloadfilename=maven-2a0abfc6-plexus-classworlds-1.2-alpha-7.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/1.2-alpha-9/plexus-classworlds-1.2-alpha-9.pom;name=maven-224fe4d0;downloadfilename=maven-224fe4d0-plexus-classworlds-1.2-alpha-9.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/1.4/plexus-classworlds-1.4.pom;name=maven-287bbac3;downloadfilename=maven-287bbac3-plexus-classworlds-1.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.2.3/plexus-classworlds-2.2.3.jar;name=maven-7d95ad21;downloadfilename=maven-7d95ad21-plexus-classworlds-2.2.3.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.2.3/plexus-classworlds-2.2.3.pom;name=maven-a2d14b67;downloadfilename=maven-a2d14b67-plexus-classworlds-2.2.3.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.4/plexus-classworlds-2.4.jar;name=maven-259d528a;downloadfilename=maven-259d528a-plexus-classworlds-2.4.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.4/plexus-classworlds-2.4.pom;name=maven-c0439c2b;downloadfilename=maven-c0439c2b-plexus-classworlds-2.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.5.1/plexus-classworlds-2.5.1.pom;name=maven-bc1f058e;downloadfilename=maven-bc1f058e-plexus-classworlds-2.5.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.5.2/plexus-classworlds-2.5.2.jar;name=maven-b2931d41;downloadfilename=maven-b2931d41-plexus-classworlds-2.5.2.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.5.2/plexus-classworlds-2.5.2.pom;name=maven-89811897;downloadfilename=maven-89811897-plexus-classworlds-2.5.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-classworlds/2.6.0/plexus-classworlds-2.6.0.pom;name=maven-469a6c59;downloadfilename=maven-469a6c59-plexus-classworlds-2.6.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compiler-api/2.8.4/plexus-compiler-api-2.8.4.jar;name=maven-ea80e16c;downloadfilename=maven-ea80e16c-plexus-compiler-api-2.8.4.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compiler-api/2.8.4/plexus-compiler-api-2.8.4.pom;name=maven-822b617c;downloadfilename=maven-822b617c-plexus-compiler-api-2.8.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compiler-javac/2.8.4/plexus-compiler-javac-2.8.4.jar;name=maven-a37a6d56;downloadfilename=maven-a37a6d56-plexus-compiler-javac-2.8.4.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compiler-javac/2.8.4/plexus-compiler-javac-2.8.4.pom;name=maven-1b46ab52;downloadfilename=maven-1b46ab52-plexus-compiler-javac-2.8.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compiler-manager/2.8.4/plexus-compiler-manager-2.8.4.jar;name=maven-ec139721;downloadfilename=maven-ec139721-plexus-compiler-manager-2.8.4.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compiler-manager/2.8.4/plexus-compiler-manager-2.8.4.pom;name=maven-4e9353e4;downloadfilename=maven-4e9353e4-plexus-compiler-manager-2.8.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compiler/2.8.4/plexus-compiler-2.8.4.pom;name=maven-90de8882;downloadfilename=maven-90de8882-plexus-compiler-2.8.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-compilers/2.8.4/plexus-compilers-2.8.4.pom;name=maven-82a8175c;downloadfilename=maven-82a8175c-plexus-compilers-2.8.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/1.0-beta-3.0.5/plexus-component-annotations-1.0-beta-3.0.5.pom;name=maven-e6f2502b;downloadfilename=maven-e6f2502b-plexus-component-annotations-1.0-beta-3.0.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/1.5.4/plexus-component-annotations-1.5.4.pom;name=maven-0124227b;downloadfilename=maven-0124227b-plexus-component-annotations-1.5.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/1.5.5/plexus-component-annotations-1.5.5.jar;name=maven-4df7a6a7;downloadfilename=maven-4df7a6a7-plexus-component-annotations-1.5.5.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/1.5.5/plexus-component-annotations-1.5.5.pom;name=maven-815f3ec3;downloadfilename=maven-815f3ec3-plexus-component-annotations-1.5.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/1.6/plexus-component-annotations-1.6.pom;name=maven-593a0ff0;downloadfilename=maven-593a0ff0-plexus-component-annotations-1.6.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/1.7.1/plexus-component-annotations-1.7.1.jar;name=maven-a7fee943;downloadfilename=maven-a7fee943-plexus-component-annotations-1.7.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/1.7.1/plexus-component-annotations-1.7.1.pom;name=maven-a909a0cb;downloadfilename=maven-a909a0cb-plexus-component-annotations-1.7.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/2.0.0/plexus-component-annotations-2.0.0.jar;name=maven-405eef6f;downloadfilename=maven-405eef6f-plexus-component-annotations-2.0.0.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/2.0.0/plexus-component-annotations-2.0.0.pom;name=maven-dcf19361;downloadfilename=maven-dcf19361-plexus-component-annotations-2.0.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-component-annotations/2.1.1/plexus-component-annotations-2.1.1.pom;name=maven-2389d533;downloadfilename=maven-2389d533-plexus-component-annotations-2.1.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-components/1.1.12/plexus-components-1.1.12.pom;name=maven-a8543650;downloadfilename=maven-a8543650-plexus-components-1.1.12.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-components/1.1.14/plexus-components-1.1.14.pom;name=maven-381d72c5;downloadfilename=maven-381d72c5-plexus-components-1.1.14.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-components/1.1.15/plexus-components-1.1.15.pom;name=maven-7940cd30;downloadfilename=maven-7940cd30-plexus-components-1.1.15.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-components/1.1.18/plexus-components-1.1.18.pom;name=maven-ef5dbc7f;downloadfilename=maven-ef5dbc7f-plexus-components-1.1.18.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-components/1.3.1/plexus-components-1.3.1.pom;name=maven-8cbcb2aa;downloadfilename=maven-8cbcb2aa-plexus-components-1.3.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-components/4.0/plexus-components-4.0.pom;name=maven-1a5c0f95;downloadfilename=maven-1a5c0f95-plexus-components-4.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-alpha-20/plexus-container-default-1.0-alpha-20.pom;name=maven-5fe611b0;downloadfilename=maven-5fe611b0-plexus-container-default-1.0-alpha-20.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-alpha-30/plexus-container-default-1.0-alpha-30.jar;name=maven-ef5fa49a;downloadfilename=maven-ef5fa49a-plexus-container-default-1.0-alpha-30.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-alpha-30/plexus-container-default-1.0-alpha-30.pom;name=maven-8858248d;downloadfilename=maven-8858248d-plexus-container-default-1.0-alpha-30.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-alpha-9-stable-1/plexus-container-default-1.0-alpha-9-stable-1.pom;name=maven-ef71d45a;downloadfilename=maven-ef71d45a-plexus-container-default-1.0-alpha-9-stable-1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-alpha-9/plexus-container-default-1.0-alpha-9.jar;name=maven-dccfc47a;downloadfilename=maven-dccfc47a-plexus-container-default-1.0-alpha-9.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-alpha-9/plexus-container-default-1.0-alpha-9.pom;name=maven-8864b08e;downloadfilename=maven-8864b08e-plexus-container-default-1.0-alpha-9.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-beta-3.0.5/plexus-container-default-1.0-beta-3.0.5.jar;name=maven-00aa0be0;downloadfilename=maven-00aa0be0-plexus-container-default-1.0-beta-3.0.5.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.0-beta-3.0.5/plexus-container-default-1.0-beta-3.0.5.pom;name=maven-3d90bbd9;downloadfilename=maven-3d90bbd9-plexus-container-default-1.0-beta-3.0.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/1.7.1/plexus-container-default-1.7.1.pom;name=maven-8ae58b62;downloadfilename=maven-8ae58b62-plexus-container-default-1.7.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/2.1.0/plexus-container-default-2.1.0.jar;name=maven-6dceb124;downloadfilename=maven-6dceb124-plexus-container-default-2.1.0.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-container-default/2.1.0/plexus-container-default-2.1.0.pom;name=maven-8b8c20e6;downloadfilename=maven-8b8c20e6-plexus-container-default-2.1.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.0-alpha-20/plexus-containers-1.0-alpha-20.pom;name=maven-3e48e181;downloadfilename=maven-3e48e181-plexus-containers-1.0-alpha-20.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.0-alpha-30/plexus-containers-1.0-alpha-30.pom;name=maven-74b039c9;downloadfilename=maven-74b039c9-plexus-containers-1.0-alpha-30.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.0-beta-3.0.5/plexus-containers-1.0-beta-3.0.5.pom;name=maven-f53a82db;downloadfilename=maven-f53a82db-plexus-containers-1.0-beta-3.0.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.0.3/plexus-containers-1.0.3.pom;name=maven-7c75075b;downloadfilename=maven-7c75075b-plexus-containers-1.0.3.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.5.4/plexus-containers-1.5.4.pom;name=maven-18b4a1b0;downloadfilename=maven-18b4a1b0-plexus-containers-1.5.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.5.5/plexus-containers-1.5.5.pom;name=maven-1bc26482;downloadfilename=maven-1bc26482-plexus-containers-1.5.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.6/plexus-containers-1.6.pom;name=maven-0829f2a5;downloadfilename=maven-0829f2a5-plexus-containers-1.6.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/1.7.1/plexus-containers-1.7.1.pom;name=maven-5566a0bb;downloadfilename=maven-5566a0bb-plexus-containers-1.7.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/2.0.0/plexus-containers-2.0.0.pom;name=maven-be5e3f8e;downloadfilename=maven-be5e3f8e-plexus-containers-2.0.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/2.1.0/plexus-containers-2.1.0.pom;name=maven-94d5aedb;downloadfilename=maven-94d5aedb-plexus-containers-2.1.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-containers/2.1.1/plexus-containers-2.1.1.pom;name=maven-c129ae94;downloadfilename=maven-c129ae94-plexus-containers-2.1.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-i18n/1.0-beta-10/plexus-i18n-1.0-beta-10.jar;name=maven-b87f25b5;downloadfilename=maven-b87f25b5-plexus-i18n-1.0-beta-10.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-i18n/1.0-beta-10/plexus-i18n-1.0-beta-10.pom;name=maven-4073a94a;downloadfilename=maven-4073a94a-plexus-i18n-1.0-beta-10.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-i18n/1.0-beta-7/plexus-i18n-1.0-beta-7.jar;name=maven-fff07392;downloadfilename=maven-fff07392-plexus-i18n-1.0-beta-7.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-i18n/1.0-beta-7/plexus-i18n-1.0-beta-7.pom;name=maven-9a4c894f;downloadfilename=maven-9a4c894f-plexus-i18n-1.0-beta-7.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.1/plexus-interpolation-1.1.jar;name=maven-b4ecee4e;downloadfilename=maven-b4ecee4e-plexus-interpolation-1.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.1/plexus-interpolation-1.1.pom;name=maven-72f6babf;downloadfilename=maven-72f6babf-plexus-interpolation-1.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.11/plexus-interpolation-1.11.pom;name=maven-b84d281f;downloadfilename=maven-b84d281f-plexus-interpolation-1.11.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.14/plexus-interpolation-1.14.jar;name=maven-7fc63378;downloadfilename=maven-7fc63378-plexus-interpolation-1.14.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.14/plexus-interpolation-1.14.pom;name=maven-d08155c4;downloadfilename=maven-d08155c4-plexus-interpolation-1.14.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.21/plexus-interpolation-1.21.jar;name=maven-aba79805;downloadfilename=maven-aba79805-plexus-interpolation-1.21.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.21/plexus-interpolation-1.21.pom;name=maven-e078ac87;downloadfilename=maven-e078ac87-plexus-interpolation-1.21.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.24/plexus-interpolation-1.24.jar;name=maven-8fe2be04;downloadfilename=maven-8fe2be04-plexus-interpolation-1.24.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.24/plexus-interpolation-1.24.pom;name=maven-b5d8bac2;downloadfilename=maven-b5d8bac2-plexus-interpolation-1.24.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.25/plexus-interpolation-1.25.pom;name=maven-9eb551c0;downloadfilename=maven-9eb551c0-plexus-interpolation-1.25.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.26/plexus-interpolation-1.26.jar;name=maven-b3b5412c;downloadfilename=maven-b3b5412c-plexus-interpolation-1.26.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-interpolation/1.26/plexus-interpolation-1.26.pom;name=maven-e1c10b3a;downloadfilename=maven-e1c10b3a-plexus-interpolation-1.26.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-io/3.2.0/plexus-io-3.2.0.jar;name=maven-15cf8cbd;downloadfilename=maven-15cf8cbd-plexus-io-3.2.0.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-io/3.2.0/plexus-io-3.2.0.pom;name=maven-726b0780;downloadfilename=maven-726b0780-plexus-io-3.2.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-io/3.4.0/plexus-io-3.4.0.pom;name=maven-962b8691;downloadfilename=maven-962b8691-plexus-io-3.4.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-io/3.4.1/plexus-io-3.4.1.jar;name=maven-ac3be07c;downloadfilename=maven-ac3be07c-plexus-io-3.4.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-io/3.4.1/plexus-io-3.4.1.pom;name=maven-7cd6047a;downloadfilename=maven-7cd6047a-plexus-io-3.4.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-java/0.9.10/plexus-java-0.9.10.jar;name=maven-9f4c82ea;downloadfilename=maven-9f4c82ea-plexus-java-0.9.10.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-java/0.9.10/plexus-java-0.9.10.pom;name=maven-b0013096;downloadfilename=maven-b0013096-plexus-java-0.9.10.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-java/1.1.1/plexus-java-1.1.1.jar;name=maven-cb4f7ae0;downloadfilename=maven-cb4f7ae0-plexus-java-1.1.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-java/1.1.1/plexus-java-1.1.1.pom;name=maven-c8c2424f;downloadfilename=maven-c8c2424f-plexus-java-1.1.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-languages/0.9.10/plexus-languages-0.9.10.pom;name=maven-863adcfb;downloadfilename=maven-863adcfb-plexus-languages-0.9.10.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-languages/1.1.1/plexus-languages-1.1.1.pom;name=maven-baf16816;downloadfilename=maven-baf16816-plexus-languages-1.1.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-resources/1.0.1/plexus-resources-1.0.1.jar;name=maven-04a61294;downloadfilename=maven-04a61294-plexus-resources-1.0.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-resources/1.0.1/plexus-resources-1.0.1.pom;name=maven-1ad48f9a;downloadfilename=maven-1ad48f9a-plexus-resources-1.0.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-resources/1.1.0/plexus-resources-1.1.0.jar;name=maven-566b1327;downloadfilename=maven-566b1327-plexus-resources-1.1.0.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-resources/1.1.0/plexus-resources-1.1.0.pom;name=maven-1bed2cda;downloadfilename=maven-1bed2cda-plexus-resources-1.1.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.0.4/plexus-utils-1.0.4.pom;name=maven-36623a95;downloadfilename=maven-36623a95-plexus-utils-1.0.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.1/plexus-utils-1.1.pom;name=maven-e1772a8a;downloadfilename=maven-e1772a8a-plexus-utils-1.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.3/plexus-utils-1.3.pom;name=maven-29fd54ef;downloadfilename=maven-29fd54ef-plexus-utils-1.3.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.4.1/plexus-utils-1.4.1.pom;name=maven-894261f5;downloadfilename=maven-894261f5-plexus-utils-1.4.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.4.2/plexus-utils-1.4.2.pom;name=maven-93d6675b;downloadfilename=maven-93d6675b-plexus-utils-1.4.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.4.5/plexus-utils-1.4.5.pom;name=maven-687d05a9;downloadfilename=maven-687d05a9-plexus-utils-1.4.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.4.6/plexus-utils-1.4.6.pom;name=maven-6c681268;downloadfilename=maven-6c681268-plexus-utils-1.4.6.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.5.12/plexus-utils-1.5.12.pom;name=maven-e19904ff;downloadfilename=maven-e19904ff-plexus-utils-1.5.12.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.5.15/plexus-utils-1.5.15.pom;name=maven-12a3c9a3;downloadfilename=maven-12a3c9a3-plexus-utils-1.5.15.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.5.5/plexus-utils-1.5.5.pom;name=maven-f860675c;downloadfilename=maven-f860675c-plexus-utils-1.5.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.5.6/plexus-utils-1.5.6.jar;name=maven-6990ec1b;downloadfilename=maven-6990ec1b-plexus-utils-1.5.6.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.5.6/plexus-utils-1.5.6.pom;name=maven-0d473f85;downloadfilename=maven-0d473f85-plexus-utils-1.5.6.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/1.5.8/plexus-utils-1.5.8.pom;name=maven-1ff4fb95;downloadfilename=maven-1ff4fb95-plexus-utils-1.5.8.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/2.0.4/plexus-utils-2.0.4.jar;name=maven-6a17cfbf;downloadfilename=maven-6a17cfbf-plexus-utils-2.0.4.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/2.0.4/plexus-utils-2.0.4.pom;name=maven-2896dbf5;downloadfilename=maven-2896dbf5-plexus-utils-2.0.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/2.0.5/plexus-utils-2.0.5.pom;name=maven-35bc7d12;downloadfilename=maven-35bc7d12-plexus-utils-2.0.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/2.0.6/plexus-utils-2.0.6.pom;name=maven-fddad4fa;downloadfilename=maven-fddad4fa-plexus-utils-2.0.6.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/2.1/plexus-utils-2.1.pom;name=maven-9f4ac698;downloadfilename=maven-9f4ac698-plexus-utils-2.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.10/plexus-utils-3.0.10.pom;name=maven-1f4ed909;downloadfilename=maven-1f4ed909-plexus-utils-3.0.10.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.15/plexus-utils-3.0.15.pom;name=maven-b4fe0bed;downloadfilename=maven-b4fe0bed-plexus-utils-3.0.15.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.17/plexus-utils-3.0.17.pom;name=maven-e5f820f0;downloadfilename=maven-e5f820f0-plexus-utils-3.0.17.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.20/plexus-utils-3.0.20.pom;name=maven-8ded3e5d;downloadfilename=maven-8ded3e5d-plexus-utils-3.0.20.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.22/plexus-utils-3.0.22.jar;name=maven-0f31c44b;downloadfilename=maven-0f31c44b-plexus-utils-3.0.22.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.22/plexus-utils-3.0.22.pom;name=maven-f20db219;downloadfilename=maven-f20db219-plexus-utils-3.0.22.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.24/plexus-utils-3.0.24.jar;name=maven-83ee748b;downloadfilename=maven-83ee748b-plexus-utils-3.0.24.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.24/plexus-utils-3.0.24.pom;name=maven-11067f6a;downloadfilename=maven-11067f6a-plexus-utils-3.0.24.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.0.8/plexus-utils-3.0.8.pom;name=maven-0f0794dc;downloadfilename=maven-0f0794dc-plexus-utils-3.0.8.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.1.0/plexus-utils-3.1.0.pom;name=maven-1473d1eb;downloadfilename=maven-1473d1eb-plexus-utils-3.1.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.1.1/plexus-utils-3.1.1.pom;name=maven-6e9ef6a4;downloadfilename=maven-6e9ef6a4-plexus-utils-3.1.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.3.0/plexus-utils-3.3.0.jar;name=maven-76d17479;downloadfilename=maven-76d17479-plexus-utils-3.3.0.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.3.0/plexus-utils-3.3.0.pom;name=maven-79c97920;downloadfilename=maven-79c97920-plexus-utils-3.3.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.5.0/plexus-utils-3.5.0.pom;name=maven-aa4ea451;downloadfilename=maven-aa4ea451-plexus-utils-3.5.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.5.1/plexus-utils-3.5.1.jar;name=maven-86e0255d;downloadfilename=maven-86e0255d-plexus-utils-3.5.1.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-utils/3.5.1/plexus-utils-3.5.1.pom;name=maven-94ff68ed;downloadfilename=maven-94ff68ed-plexus-utils-3.5.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-velocity/1.1.7/plexus-velocity-1.1.7.jar;name=maven-1c9c994f;downloadfilename=maven-1c9c994f-plexus-velocity-1.1.7.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-velocity/1.1.7/plexus-velocity-1.1.7.pom;name=maven-f3812df6;downloadfilename=maven-f3812df6-plexus-velocity-1.1.7.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-velocity/1.1.8/plexus-velocity-1.1.8.jar;name=maven-36b3ea3d;downloadfilename=maven-36b3ea3d-plexus-velocity-1.1.8.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-velocity/1.1.8/plexus-velocity-1.1.8.pom;name=maven-9da04533;downloadfilename=maven-9da04533-plexus-velocity-1.1.8.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-velocity/1.2/plexus-velocity-1.2.jar;name=maven-b4c4a0db;downloadfilename=maven-b4c4a0db-plexus-velocity-1.2.jar \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus-velocity/1.2/plexus-velocity-1.2.pom;name=maven-508a1682;downloadfilename=maven-508a1682-plexus-velocity-1.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/1.0.10/plexus-1.0.10.pom;name=maven-09b999a9;downloadfilename=maven-09b999a9-plexus-1.0.10.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/1.0.11/plexus-1.0.11.pom;name=maven-5197630d;downloadfilename=maven-5197630d-plexus-1.0.11.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/1.0.12/plexus-1.0.12.pom;name=maven-e3feb169;downloadfilename=maven-e3feb169-plexus-1.0.12.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/1.0.4/plexus-1.0.4.pom;name=maven-2242fd02;downloadfilename=maven-2242fd02-plexus-1.0.4.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/1.0.8/plexus-1.0.8.pom;name=maven-a89a2f99;downloadfilename=maven-a89a2f99-plexus-1.0.8.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/1.0.9/plexus-1.0.9.pom;name=maven-11a98760;downloadfilename=maven-11a98760-plexus-1.0.9.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/10/plexus-10.pom;name=maven-bba9c521;downloadfilename=maven-bba9c521-plexus-10.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/2.0.0/plexus-2.0.0.pom;name=maven-6a93acd5;downloadfilename=maven-6a93acd5-plexus-2.0.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/2.0.2/plexus-2.0.2.pom;name=maven-e246e2a0;downloadfilename=maven-e246e2a0-plexus-2.0.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/2.0.3/plexus-2.0.3.pom;name=maven-fcc5670d;downloadfilename=maven-fcc5670d-plexus-2.0.3.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/2.0.5/plexus-2.0.5.pom;name=maven-72b31dc1;downloadfilename=maven-72b31dc1-plexus-2.0.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/2.0.6/plexus-2.0.6.pom;name=maven-bea12e74;downloadfilename=maven-bea12e74-plexus-2.0.6.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/2.0.7/plexus-2.0.7.pom;name=maven-2b590620;downloadfilename=maven-2b590620-plexus-2.0.7.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/3.2/plexus-3.2.pom;name=maven-1c7c732f;downloadfilename=maven-1c7c732f-plexus-3.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/3.3.1/plexus-3.3.1.pom;name=maven-6ec96f88;downloadfilename=maven-6ec96f88-plexus-3.3.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/3.3.2/plexus-3.3.2.pom;name=maven-2fd3853a;downloadfilename=maven-2fd3853a-plexus-3.3.2.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/3.3/plexus-3.3.pom;name=maven-3d2ad3a8;downloadfilename=maven-3d2ad3a8-plexus-3.3.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/4.0/plexus-4.0.pom;name=maven-0a1b692d;downloadfilename=maven-0a1b692d-plexus-4.0.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/5.1/plexus-5.1.pom;name=maven-a343e44f;downloadfilename=maven-a343e44f-plexus-5.1.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/6.5/plexus-6.5.pom;name=maven-737ff220;downloadfilename=maven-737ff220-plexus-6.5.pom \
           https://repo1.maven.org/maven2/org/codehaus/plexus/plexus/8/plexus-8.pom;name=maven-ffa349db;downloadfilename=maven-ffa349db-plexus-8.pom \
           https://repo1.maven.org/maven2/org/codehaus/woodstox/wstx-asl/3.2.6/wstx-asl-3.2.6.jar;name=maven-03cbe8dc;downloadfilename=maven-03cbe8dc-wstx-asl-3.2.6.jar \
           https://repo1.maven.org/maven2/org/codehaus/woodstox/wstx-asl/3.2.6/wstx-asl-3.2.6.pom;name=maven-784db534;downloadfilename=maven-784db534-wstx-asl-3.2.6.pom \
           https://repo1.maven.org/maven2/org/dom4j/dom4j/2.1.1/dom4j-2.1.1.jar;name=maven-a2ef5fb4;downloadfilename=maven-a2ef5fb4-dom4j-2.1.1.jar \
           https://repo1.maven.org/maven2/org/dom4j/dom4j/2.1.1/dom4j-2.1.1.pom;name=maven-c59270ec;downloadfilename=maven-c59270ec-dom4j-2.1.1.pom \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-api/1.0.0.v20140518/aether-api-1.0.0.v20140518.jar;name=maven-84b98521;downloadfilename=maven-84b98521-aether-api-1.0.0.v20140518.jar \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-api/1.0.0.v20140518/aether-api-1.0.0.v20140518.pom;name=maven-2cbb6b66;downloadfilename=maven-2cbb6b66-aether-api-1.0.0.v20140518.pom \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-impl/1.0.0.v20140518/aether-impl-1.0.0.v20140518.jar;name=maven-9a9b60e6;downloadfilename=maven-9a9b60e6-aether-impl-1.0.0.v20140518.jar \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-impl/1.0.0.v20140518/aether-impl-1.0.0.v20140518.pom;name=maven-5a80a732;downloadfilename=maven-5a80a732-aether-impl-1.0.0.v20140518.pom \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-spi/1.0.0.v20140518/aether-spi-1.0.0.v20140518.jar;name=maven-a3266d12;downloadfilename=maven-a3266d12-aether-spi-1.0.0.v20140518.jar \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-spi/1.0.0.v20140518/aether-spi-1.0.0.v20140518.pom;name=maven-7d547087;downloadfilename=maven-7d547087-aether-spi-1.0.0.v20140518.pom \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-util/0.9.0.M2/aether-util-0.9.0.M2.jar;name=maven-7d62b0fd;downloadfilename=maven-7d62b0fd-aether-util-0.9.0.M2.jar \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-util/0.9.0.M2/aether-util-0.9.0.M2.pom;name=maven-8e1f27e5;downloadfilename=maven-8e1f27e5-aether-util-0.9.0.M2.pom \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-util/1.0.0.v20140518/aether-util-1.0.0.v20140518.jar;name=maven-aff09516;downloadfilename=maven-aff09516-aether-util-1.0.0.v20140518.jar \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether-util/1.0.0.v20140518/aether-util-1.0.0.v20140518.pom;name=maven-5c8b507a;downloadfilename=maven-5c8b507a-aether-util-1.0.0.v20140518.pom \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether/0.9.0.M2/aether-0.9.0.M2.pom;name=maven-30bf8c64;downloadfilename=maven-30bf8c64-aether-0.9.0.M2.pom \
           https://repo1.maven.org/maven2/org/eclipse/aether/aether/1.0.0.v20140518/aether-1.0.0.v20140518.pom;name=maven-606b5fa0;downloadfilename=maven-606b5fa0-aether-1.0.0.v20140518.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.inject/0.0.0.M2a/org.eclipse.sisu.inject-0.0.0.M2a.jar;name=maven-3e745c61;downloadfilename=maven-3e745c61-org.eclipse.sisu.inject-0.0.0.M2a.jar \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.inject/0.0.0.M2a/org.eclipse.sisu.inject-0.0.0.M2a.pom;name=maven-77df04bd;downloadfilename=maven-77df04bd-org.eclipse.sisu.inject-0.0.0.M2a.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.inject/0.3.0.M1/org.eclipse.sisu.inject-0.3.0.M1.pom;name=maven-d95ec995;downloadfilename=maven-d95ec995-org.eclipse.sisu.inject-0.3.0.M1.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.inject/0.3.3/org.eclipse.sisu.inject-0.3.3.jar;name=maven-c6935e0b;downloadfilename=maven-c6935e0b-org.eclipse.sisu.inject-0.3.3.jar \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.inject/0.3.3/org.eclipse.sisu.inject-0.3.3.pom;name=maven-2d7c4eab;downloadfilename=maven-2d7c4eab-org.eclipse.sisu.inject-0.3.3.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.inject/0.3.5/org.eclipse.sisu.inject-0.3.5.pom;name=maven-c2976972;downloadfilename=maven-c2976972-org.eclipse.sisu.inject-0.3.5.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.plexus/0.0.0.M2a/org.eclipse.sisu.plexus-0.0.0.M2a.jar;name=maven-03df9043;downloadfilename=maven-03df9043-org.eclipse.sisu.plexus-0.0.0.M2a.jar \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.plexus/0.0.0.M2a/org.eclipse.sisu.plexus-0.0.0.M2a.pom;name=maven-215b1dd8;downloadfilename=maven-215b1dd8-org.eclipse.sisu.plexus-0.0.0.M2a.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.plexus/0.3.0.M1/org.eclipse.sisu.plexus-0.3.0.M1.pom;name=maven-68121f46;downloadfilename=maven-68121f46-org.eclipse.sisu.plexus-0.3.0.M1.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.plexus/0.3.3/org.eclipse.sisu.plexus-0.3.3.jar;name=maven-98045f5e;downloadfilename=maven-98045f5e-org.eclipse.sisu.plexus-0.3.3.jar \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.plexus/0.3.3/org.eclipse.sisu.plexus-0.3.3.pom;name=maven-aa05f00a;downloadfilename=maven-aa05f00a-org.eclipse.sisu.plexus-0.3.3.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/org.eclipse.sisu.plexus/0.3.5/org.eclipse.sisu.plexus-0.3.5.pom;name=maven-786523c9;downloadfilename=maven-786523c9-org.eclipse.sisu.plexus-0.3.5.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-inject/0.0.0.M2a/sisu-inject-0.0.0.M2a.pom;name=maven-6ea322ba;downloadfilename=maven-6ea322ba-sisu-inject-0.0.0.M2a.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-inject/0.3.0.M1/sisu-inject-0.3.0.M1.pom;name=maven-f505692e;downloadfilename=maven-f505692e-sisu-inject-0.3.0.M1.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-inject/0.3.3/sisu-inject-0.3.3.pom;name=maven-6476b9c3;downloadfilename=maven-6476b9c3-sisu-inject-0.3.3.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-inject/0.3.5/sisu-inject-0.3.5.pom;name=maven-5f32ecab;downloadfilename=maven-5f32ecab-sisu-inject-0.3.5.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-plexus/0.0.0.M2a/sisu-plexus-0.0.0.M2a.pom;name=maven-83769dbe;downloadfilename=maven-83769dbe-sisu-plexus-0.0.0.M2a.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-plexus/0.3.0.M1/sisu-plexus-0.3.0.M1.pom;name=maven-180e15a1;downloadfilename=maven-180e15a1-sisu-plexus-0.3.0.M1.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-plexus/0.3.3/sisu-plexus-0.3.3.pom;name=maven-5f366879;downloadfilename=maven-5f366879-sisu-plexus-0.3.3.pom \
           https://repo1.maven.org/maven2/org/eclipse/sisu/sisu-plexus/0.3.5/sisu-plexus-0.3.5.pom;name=maven-6eba0902;downloadfilename=maven-6eba0902-sisu-plexus-0.3.5.pom \
           https://repo1.maven.org/maven2/org/glassfish/jaxb/jaxb-bom/2.2.11/jaxb-bom-2.2.11.pom;name=maven-a52e6850;downloadfilename=maven-a52e6850-jaxb-bom-2.2.11.pom \
           https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar;name=maven-66fdef91;downloadfilename=maven-66fdef91-hamcrest-core-1.3.jar \
           https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.pom;name=maven-fde386a7;downloadfilename=maven-fde386a7-hamcrest-core-1.3.pom \
           https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/2.2/hamcrest-core-2.2.jar;name=maven-094f5d92;downloadfilename=maven-094f5d92-hamcrest-core-2.2.jar \
           https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/2.2/hamcrest-core-2.2.pom;name=maven-f7fde2ff;downloadfilename=maven-f7fde2ff-hamcrest-core-2.2.pom \
           https://repo1.maven.org/maven2/org/hamcrest/hamcrest-parent/1.3/hamcrest-parent-1.3.pom;name=maven-6d535f94;downloadfilename=maven-6d535f94-hamcrest-parent-1.3.pom \
           https://repo1.maven.org/maven2/org/hamcrest/hamcrest/2.2/hamcrest-2.2.jar;name=maven-5e62846a;downloadfilename=maven-5e62846a-hamcrest-2.2.jar \
           https://repo1.maven.org/maven2/org/hamcrest/hamcrest/2.2/hamcrest-2.2.pom;name=maven-b3613737;downloadfilename=maven-b3613737-hamcrest-2.2.pom \
           https://repo1.maven.org/maven2/org/hamcrest/java-hamcrest/2.0.0.0/java-hamcrest-2.0.0.0.jar;name=maven-09bc7044;downloadfilename=maven-09bc7044-java-hamcrest-2.0.0.0.jar \
           https://repo1.maven.org/maven2/org/hamcrest/java-hamcrest/2.0.0.0/java-hamcrest-2.0.0.0.pom;name=maven-4118ca65;downloadfilename=maven-4118ca65-java-hamcrest-2.0.0.0.pom \
           https://repo1.maven.org/maven2/org/iq80/snappy/snappy/0.4/snappy-0.4.jar;name=maven-46a0c87d;downloadfilename=maven-46a0c87d-snappy-0.4.jar \
           https://repo1.maven.org/maven2/org/iq80/snappy/snappy/0.4/snappy-0.4.pom;name=maven-a709ce17;downloadfilename=maven-a709ce17-snappy-0.4.pom \
           https://repo1.maven.org/maven2/org/jacoco/jacoco-maven-plugin/0.8.5/jacoco-maven-plugin-0.8.5.jar;name=maven-d0bbb33c;downloadfilename=maven-d0bbb33c-jacoco-maven-plugin-0.8.5.jar \
           https://repo1.maven.org/maven2/org/jacoco/jacoco-maven-plugin/0.8.5/jacoco-maven-plugin-0.8.5.pom;name=maven-8fafc748;downloadfilename=maven-8fafc748-jacoco-maven-plugin-0.8.5.pom \
           https://repo1.maven.org/maven2/org/jacoco/org.jacoco.agent/0.8.5/org.jacoco.agent-0.8.5-runtime.jar;name=maven-6732c116;downloadfilename=maven-6732c116-org.jacoco.agent-0.8.5-runtime.jar \
           https://repo1.maven.org/maven2/org/jacoco/org.jacoco.agent/0.8.5/org.jacoco.agent-0.8.5.pom;name=maven-c3b2f50b;downloadfilename=maven-c3b2f50b-org.jacoco.agent-0.8.5.pom \
           https://repo1.maven.org/maven2/org/jacoco/org.jacoco.build/0.8.5/org.jacoco.build-0.8.5.pom;name=maven-ad6e40d2;downloadfilename=maven-ad6e40d2-org.jacoco.build-0.8.5.pom \
           https://repo1.maven.org/maven2/org/jacoco/org.jacoco.core/0.8.5/org.jacoco.core-0.8.5.jar;name=maven-945818d1;downloadfilename=maven-945818d1-org.jacoco.core-0.8.5.jar \
           https://repo1.maven.org/maven2/org/jacoco/org.jacoco.core/0.8.5/org.jacoco.core-0.8.5.pom;name=maven-2df79bbe;downloadfilename=maven-2df79bbe-org.jacoco.core-0.8.5.pom \
           https://repo1.maven.org/maven2/org/jacoco/org.jacoco.report/0.8.5/org.jacoco.report-0.8.5.jar;name=maven-c83e687b;downloadfilename=maven-c83e687b-org.jacoco.report-0.8.5.jar \
           https://repo1.maven.org/maven2/org/jacoco/org.jacoco.report/0.8.5/org.jacoco.report-0.8.5.pom;name=maven-574cc0a2;downloadfilename=maven-574cc0a2-org.jacoco.report-0.8.5.pom \
           https://repo1.maven.org/maven2/org/jboss/weld/weld-api-bom/1.0/weld-api-bom-1.0.pom;name=maven-8f74dc3a;downloadfilename=maven-8f74dc3a-weld-api-bom-1.0.pom \
           https://repo1.maven.org/maven2/org/jboss/weld/weld-api-parent/1.0/weld-api-parent-1.0.pom;name=maven-1fb0dbd2;downloadfilename=maven-1fb0dbd2-weld-api-parent-1.0.pom \
           https://repo1.maven.org/maven2/org/jboss/weld/weld-parent/26/weld-parent-26.pom;name=maven-13023471;downloadfilename=maven-13023471-weld-parent-26.pom \
           https://repo1.maven.org/maven2/org/jboss/weld/weld-parent/6/weld-parent-6.pom;name=maven-74ab64d9;downloadfilename=maven-74ab64d9-weld-parent-6.pom \
           https://repo1.maven.org/maven2/org/jdom/jdom2/2.0.6/jdom2-2.0.6.jar;name=maven-1345f11b;downloadfilename=maven-1345f11b-jdom2-2.0.6.jar \
           https://repo1.maven.org/maven2/org/jdom/jdom2/2.0.6/jdom2-2.0.6.pom;name=maven-47b23a79;downloadfilename=maven-47b23a79-jdom2-2.0.6.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.10.3/junit-bom-5.10.3.pom;name=maven-10937d44;downloadfilename=maven-10937d44-junit-bom-5.10.3.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.11.0-M2/junit-bom-5.11.0-M2.pom;name=maven-4a3ffc4a;downloadfilename=maven-4a3ffc4a-junit-bom-5.11.0-M2.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.13.3/junit-bom-5.13.3.pom;name=maven-e3b93e9b;downloadfilename=maven-e3b93e9b-junit-bom-5.13.3.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.7.1/junit-bom-5.7.1.pom;name=maven-0b9b14a3;downloadfilename=maven-0b9b14a3-junit-bom-5.7.1.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.7.2/junit-bom-5.7.2.pom;name=maven-cd14aaa8;downloadfilename=maven-cd14aaa8-junit-bom-5.7.2.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.8.2/junit-bom-5.8.2.pom;name=maven-836069ca;downloadfilename=maven-836069ca-junit-bom-5.8.2.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.9.1/junit-bom-5.9.1.pom;name=maven-b163c1cf;downloadfilename=maven-b163c1cf-junit-bom-5.9.1.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.9.2/junit-bom-5.9.2.pom;name=maven-2ed07d65;downloadfilename=maven-2ed07d65-junit-bom-5.9.2.pom \
           https://repo1.maven.org/maven2/org/junit/junit-bom/5.9.3/junit-bom-5.9.3.pom;name=maven-4d0329cd;downloadfilename=maven-4d0329cd-junit-bom-5.9.3.pom \
           https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-api/5.8.2/junit-jupiter-api-5.8.2.jar;name=maven-1808ee87;downloadfilename=maven-1808ee87-junit-jupiter-api-5.8.2.jar \
           https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-api/5.8.2/junit-jupiter-api-5.8.2.pom;name=maven-c9bde362;downloadfilename=maven-c9bde362-junit-jupiter-api-5.8.2.pom \
           https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-engine/5.8.2/junit-jupiter-engine-5.8.2.jar;name=maven-753b7726;downloadfilename=maven-753b7726-junit-jupiter-engine-5.8.2.jar \
           https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-engine/5.8.2/junit-jupiter-engine-5.8.2.pom;name=maven-0a4b7dd9;downloadfilename=maven-0a4b7dd9-junit-jupiter-engine-5.8.2.pom \
           https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-params/5.8.2/junit-jupiter-params-5.8.2.jar;name=maven-d1c22d6f;downloadfilename=maven-d1c22d6f-junit-jupiter-params-5.8.2.jar \
           https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-params/5.8.2/junit-jupiter-params-5.8.2.pom;name=maven-b469e010;downloadfilename=maven-b469e010-junit-jupiter-params-5.8.2.pom \
           https://repo1.maven.org/maven2/org/junit/platform/junit-platform-commons/1.8.2/junit-platform-commons-1.8.2.jar;name=maven-d2e015fc;downloadfilename=maven-d2e015fc-junit-platform-commons-1.8.2.jar \
           https://repo1.maven.org/maven2/org/junit/platform/junit-platform-commons/1.8.2/junit-platform-commons-1.8.2.pom;name=maven-ce852e34;downloadfilename=maven-ce852e34-junit-platform-commons-1.8.2.pom \
           https://repo1.maven.org/maven2/org/junit/platform/junit-platform-engine/1.8.2/junit-platform-engine-1.8.2.jar;name=maven-0b7d000f;downloadfilename=maven-0b7d000f-junit-platform-engine-1.8.2.jar \
           https://repo1.maven.org/maven2/org/junit/platform/junit-platform-engine/1.8.2/junit-platform-engine-1.8.2.pom;name=maven-01686432;downloadfilename=maven-01686432-junit-platform-engine-1.8.2.pom \
           https://repo1.maven.org/maven2/org/mockito/mockito-core/4.4.0/mockito-core-4.4.0.jar;name=maven-9a5f59ad;downloadfilename=maven-9a5f59ad-mockito-core-4.4.0.jar \
           https://repo1.maven.org/maven2/org/mockito/mockito-core/4.4.0/mockito-core-4.4.0.pom;name=maven-3844e38a;downloadfilename=maven-3844e38a-mockito-core-4.4.0.pom \
           https://repo1.maven.org/maven2/org/mockito/mockito-junit-jupiter/4.4.0/mockito-junit-jupiter-4.4.0.jar;name=maven-fa76acbe;downloadfilename=maven-fa76acbe-mockito-junit-jupiter-4.4.0.jar \
           https://repo1.maven.org/maven2/org/mockito/mockito-junit-jupiter/4.4.0/mockito-junit-jupiter-4.4.0.pom;name=maven-33bbe051;downloadfilename=maven-33bbe051-mockito-junit-jupiter-4.4.0.pom \
           https://repo1.maven.org/maven2/org/mozilla/rhino/1.7.7.2/rhino-1.7.7.2.jar;name=maven-5c6dae05;downloadfilename=maven-5c6dae05-rhino-1.7.7.2.jar \
           https://repo1.maven.org/maven2/org/mozilla/rhino/1.7.7.2/rhino-1.7.7.2.pom;name=maven-07690689;downloadfilename=maven-07690689-rhino-1.7.7.2.pom \
           https://repo1.maven.org/maven2/org/objenesis/objenesis-parent/3.2/objenesis-parent-3.2.pom;name=maven-0859ba0d;downloadfilename=maven-0859ba0d-objenesis-parent-3.2.pom \
           https://repo1.maven.org/maven2/org/objenesis/objenesis/3.2/objenesis-3.2.jar;name=maven-03d960bd;downloadfilename=maven-03d960bd-objenesis-3.2.jar \
           https://repo1.maven.org/maven2/org/objenesis/objenesis/3.2/objenesis-3.2.pom;name=maven-4e10adf1;downloadfilename=maven-4e10adf1-objenesis-3.2.pom \
           https://repo1.maven.org/maven2/org/opentest4j/opentest4j/1.2.0/opentest4j-1.2.0.jar;name=maven-58812de6;downloadfilename=maven-58812de6-opentest4j-1.2.0.jar \
           https://repo1.maven.org/maven2/org/opentest4j/opentest4j/1.2.0/opentest4j-1.2.0.pom;name=maven-a96e6718;downloadfilename=maven-a96e6718-opentest4j-1.2.0.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-analysis/7.2-beta/asm-analysis-7.2-beta.pom;name=maven-48c1d38c;downloadfilename=maven-48c1d38c-asm-analysis-7.2-beta.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-analysis/7.2/asm-analysis-7.2.jar;name=maven-be922aae;downloadfilename=maven-be922aae-asm-analysis-7.2.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-analysis/7.2/asm-analysis-7.2.pom;name=maven-71faa634;downloadfilename=maven-71faa634-asm-analysis-7.2.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-analysis/7.3.1/asm-analysis-7.3.1.jar;name=maven-46b8a8ef;downloadfilename=maven-46b8a8ef-asm-analysis-7.3.1.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-analysis/7.3.1/asm-analysis-7.3.1.pom;name=maven-6deeebb2;downloadfilename=maven-6deeebb2-asm-analysis-7.3.1.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-commons/7.2-beta/asm-commons-7.2-beta.pom;name=maven-49cdcd81;downloadfilename=maven-49cdcd81-asm-commons-7.2-beta.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-commons/7.2/asm-commons-7.2.jar;name=maven-0e86b8b1;downloadfilename=maven-0e86b8b1-asm-commons-7.2.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-commons/7.2/asm-commons-7.2.pom;name=maven-190ed352;downloadfilename=maven-190ed352-asm-commons-7.2.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-commons/7.3.1/asm-commons-7.3.1.jar;name=maven-87cd8bb3;downloadfilename=maven-87cd8bb3-asm-commons-7.3.1.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-commons/7.3.1/asm-commons-7.3.1.pom;name=maven-da311eff;downloadfilename=maven-da311eff-asm-commons-7.3.1.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-tree/7.2-beta/asm-tree-7.2-beta.pom;name=maven-f88a9743;downloadfilename=maven-f88a9743-asm-tree-7.2-beta.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-tree/7.2/asm-tree-7.2.jar;name=maven-c063f5a6;downloadfilename=maven-c063f5a6-asm-tree-7.2.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-tree/7.2/asm-tree-7.2.pom;name=maven-56765f0a;downloadfilename=maven-56765f0a-asm-tree-7.2.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-tree/7.3.1/asm-tree-7.3.1.jar;name=maven-f91a4a8a;downloadfilename=maven-f91a4a8a-asm-tree-7.3.1.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-tree/7.3.1/asm-tree-7.3.1.pom;name=maven-cab166cd;downloadfilename=maven-cab166cd-asm-tree-7.3.1.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-util/7.2-beta/asm-util-7.2-beta.jar;name=maven-ee0b2064;downloadfilename=maven-ee0b2064-asm-util-7.2-beta.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-util/7.2-beta/asm-util-7.2-beta.pom;name=maven-f67c1407;downloadfilename=maven-f67c1407-asm-util-7.2-beta.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-util/7.3.1/asm-util-7.3.1.jar;name=maven-18212859;downloadfilename=maven-18212859-asm-util-7.3.1.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm-util/7.3.1/asm-util-7.3.1.pom;name=maven-0f360c30;downloadfilename=maven-0f360c30-asm-util-7.3.1.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/6.2/asm-6.2.jar;name=maven-917bda88;downloadfilename=maven-917bda88-asm-6.2.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/6.2/asm-6.2.pom;name=maven-92ec633f;downloadfilename=maven-92ec633f-asm-6.2.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/7.1/asm-7.1.jar;name=maven-4ab2fa2b;downloadfilename=maven-4ab2fa2b-asm-7.1.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/7.1/asm-7.1.pom;name=maven-0f29742e;downloadfilename=maven-0f29742e-asm-7.1.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/7.2-beta/asm-7.2-beta.pom;name=maven-68a6f0cd;downloadfilename=maven-68a6f0cd-asm-7.2-beta.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/7.2/asm-7.2.jar;name=maven-7e6cc9e9;downloadfilename=maven-7e6cc9e9-asm-7.2.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/7.2/asm-7.2.pom;name=maven-e9e529af;downloadfilename=maven-e9e529af-asm-7.2.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/7.3.1/asm-7.3.1.jar;name=maven-2f67e11c;downloadfilename=maven-2f67e11c-asm-7.3.1.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/7.3.1/asm-7.3.1.pom;name=maven-eacdcd50;downloadfilename=maven-eacdcd50-asm-7.3.1.pom \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/9.2/asm-9.2.jar;name=maven-b9d4fe4d;downloadfilename=maven-b9d4fe4d-asm-9.2.jar \
           https://repo1.maven.org/maven2/org/ow2/asm/asm/9.2/asm-9.2.pom;name=maven-dfb12a1b;downloadfilename=maven-dfb12a1b-asm-9.2.pom \
           https://repo1.maven.org/maven2/org/ow2/ow2/1.5/ow2-1.5.pom;name=maven-0f8a1b11;downloadfilename=maven-0f8a1b11-ow2-1.5.pom \
           https://repo1.maven.org/maven2/org/projectlombok/lombok/1.18.22/lombok-1.18.22.jar;name=maven-ecef1581;downloadfilename=maven-ecef1581-lombok-1.18.22.jar \
           https://repo1.maven.org/maven2/org/projectlombok/lombok/1.18.22/lombok-1.18.22.pom;name=maven-6669bd66;downloadfilename=maven-6669bd66-lombok-1.18.22.pom \
           https://repo1.maven.org/maven2/org/reactivestreams/reactive-streams/1.0.4/reactive-streams-1.0.4.jar;name=maven-f75ca597;downloadfilename=maven-f75ca597-reactive-streams-1.0.4.jar \
           https://repo1.maven.org/maven2/org/reactivestreams/reactive-streams/1.0.4/reactive-streams-1.0.4.pom;name=maven-54ba23d8;downloadfilename=maven-54ba23d8-reactive-streams-1.0.4.pom \
           https://repo1.maven.org/maven2/org/slf4j/jcl-over-slf4j/1.5.6/jcl-over-slf4j-1.5.6.pom;name=maven-d71d7748;downloadfilename=maven-d71d7748-jcl-over-slf4j-1.5.6.pom \
           https://repo1.maven.org/maven2/org/slf4j/jcl-over-slf4j/1.7.6/jcl-over-slf4j-1.7.6.jar;name=maven-d52f5e9a;downloadfilename=maven-d52f5e9a-jcl-over-slf4j-1.7.6.jar \
           https://repo1.maven.org/maven2/org/slf4j/jcl-over-slf4j/1.7.6/jcl-over-slf4j-1.7.6.pom;name=maven-1f5db46e;downloadfilename=maven-1f5db46e-jcl-over-slf4j-1.7.6.pom \
           https://repo1.maven.org/maven2/org/slf4j/jul-to-slf4j/1.7.25/jul-to-slf4j-1.7.25.jar;name=maven-416c5a0c;downloadfilename=maven-416c5a0c-jul-to-slf4j-1.7.25.jar \
           https://repo1.maven.org/maven2/org/slf4j/jul-to-slf4j/1.7.25/jul-to-slf4j-1.7.25.pom;name=maven-b30fcd17;downloadfilename=maven-b30fcd17-jul-to-slf4j-1.7.25.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.5.6/slf4j-api-1.5.6.pom;name=maven-91b0a0d0;downloadfilename=maven-91b0a0d0-slf4j-api-1.5.6.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.6.3/slf4j-api-1.6.3.pom;name=maven-1362453e;downloadfilename=maven-1362453e-slf4j-api-1.6.3.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.2/slf4j-api-1.7.2.pom;name=maven-2eaca71a;downloadfilename=maven-2eaca71a-slf4j-api-1.7.2.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.25/slf4j-api-1.7.25.pom;name=maven-7cd9d7a0;downloadfilename=maven-7cd9d7a0-slf4j-api-1.7.25.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar;name=maven-d3ef575e;downloadfilename=maven-d3ef575e-slf4j-api-1.7.36.jar \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.pom;name=maven-fb046a9c;downloadfilename=maven-fb046a9c-slf4j-api-1.7.36.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.5/slf4j-api-1.7.5.jar;name=maven-fe308252;downloadfilename=maven-fe308252-slf4j-api-1.7.5.jar \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.5/slf4j-api-1.7.5.pom;name=maven-afaf8e74;downloadfilename=maven-afaf8e74-slf4j-api-1.7.5.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.6/slf4j-api-1.7.6.jar;name=maven-059a8438;downloadfilename=maven-059a8438-slf4j-api-1.7.6.jar \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.6/slf4j-api-1.7.6.pom;name=maven-7a9e7276;downloadfilename=maven-7a9e7276-slf4j-api-1.7.6.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.8.0-beta4/slf4j-api-1.8.0-beta4.pom;name=maven-f8316d28;downloadfilename=maven-f8316d28-slf4j-api-1.8.0-beta4.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.0-alpha1/slf4j-api-2.0.0-alpha1.jar;name=maven-8df06cc1;downloadfilename=maven-8df06cc1-slf4j-api-2.0.0-alpha1.jar \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.0-alpha1/slf4j-api-2.0.0-alpha1.pom;name=maven-a775e6bb;downloadfilename=maven-a775e6bb-slf4j-api-2.0.0-alpha1.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.7/slf4j-api-2.0.7.jar;name=maven-5d6298b9;downloadfilename=maven-5d6298b9-slf4j-api-2.0.7.jar \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.7/slf4j-api-2.0.7.pom;name=maven-2d403ccf;downloadfilename=maven-2d403ccf-slf4j-api-2.0.7.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-jdk14/1.5.6/slf4j-jdk14-1.5.6.pom;name=maven-85f97344;downloadfilename=maven-85f97344-slf4j-jdk14-1.5.6.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.5.6/slf4j-parent-1.5.6.pom;name=maven-b9d17d6f;downloadfilename=maven-b9d17d6f-slf4j-parent-1.5.6.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.6.3/slf4j-parent-1.6.3.pom;name=maven-5452dde5;downloadfilename=maven-5452dde5-slf4j-parent-1.6.3.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.7.2/slf4j-parent-1.7.2.pom;name=maven-1d8e084a;downloadfilename=maven-1d8e084a-slf4j-parent-1.7.2.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.7.25/slf4j-parent-1.7.25.pom;name=maven-18f5c521;downloadfilename=maven-18f5c521-slf4j-parent-1.7.25.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.7.36/slf4j-parent-1.7.36.pom;name=maven-bb388d37;downloadfilename=maven-bb388d37-slf4j-parent-1.7.36.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.7.5/slf4j-parent-1.7.5.pom;name=maven-c43bc5a0;downloadfilename=maven-c43bc5a0-slf4j-parent-1.7.5.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.7.6/slf4j-parent-1.7.6.pom;name=maven-69d80526;downloadfilename=maven-69d80526-slf4j-parent-1.7.6.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/1.8.0-beta4/slf4j-parent-1.8.0-beta4.pom;name=maven-bafba30a;downloadfilename=maven-bafba30a-slf4j-parent-1.8.0-beta4.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/2.0.0-alpha1/slf4j-parent-2.0.0-alpha1.pom;name=maven-fd3edb9f;downloadfilename=maven-fd3edb9f-slf4j-parent-2.0.0-alpha1.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-parent/2.0.7/slf4j-parent-2.0.7.pom;name=maven-c182bb36;downloadfilename=maven-c182bb36-slf4j-parent-2.0.7.pom \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.0-alpha1/slf4j-simple-2.0.0-alpha1.jar;name=maven-3b6f446d;downloadfilename=maven-3b6f446d-slf4j-simple-2.0.0-alpha1.jar \
           https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.0-alpha1/slf4j-simple-2.0.0-alpha1.pom;name=maven-df3a8103;downloadfilename=maven-df3a8103-slf4j-simple-2.0.0-alpha1.pom \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-api/1.7/aether-api-1.7.jar;name=maven-1c5c5ac5;downloadfilename=maven-1c5c5ac5-aether-api-1.7.jar \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-api/1.7/aether-api-1.7.pom;name=maven-e855b048;downloadfilename=maven-e855b048-aether-api-1.7.pom \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-impl/1.7/aether-impl-1.7.jar;name=maven-28814985;downloadfilename=maven-28814985-aether-impl-1.7.jar \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-impl/1.7/aether-impl-1.7.pom;name=maven-0cf0bc19;downloadfilename=maven-0cf0bc19-aether-impl-1.7.pom \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-parent/1.7/aether-parent-1.7.pom;name=maven-29004012;downloadfilename=maven-29004012-aether-parent-1.7.pom \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-spi/1.7/aether-spi-1.7.jar;name=maven-f54a0a28;downloadfilename=maven-f54a0a28-aether-spi-1.7.jar \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-spi/1.7/aether-spi-1.7.pom;name=maven-a5a8a19d;downloadfilename=maven-a5a8a19d-aether-spi-1.7.pom \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-util/1.7/aether-util-1.7.jar;name=maven-ff690ffc;downloadfilename=maven-ff690ffc-aether-util-1.7.jar \
           https://repo1.maven.org/maven2/org/sonatype/aether/aether-util/1.7/aether-util-1.7.pom;name=maven-0342bdcb;downloadfilename=maven-0342bdcb-aether-util-1.7.pom \
           https://repo1.maven.org/maven2/org/sonatype/forge/forge-parent/10/forge-parent-10.pom;name=maven-c14fb9c3;downloadfilename=maven-c14fb9c3-forge-parent-10.pom \
           https://repo1.maven.org/maven2/org/sonatype/forge/forge-parent/3/forge-parent-3.pom;name=maven-03263b68;downloadfilename=maven-03263b68-forge-parent-3.pom \
           https://repo1.maven.org/maven2/org/sonatype/forge/forge-parent/38/forge-parent-38.pom;name=maven-a406af6d;downloadfilename=maven-a406af6d-forge-parent-38.pom \
           https://repo1.maven.org/maven2/org/sonatype/forge/forge-parent/4/forge-parent-4.pom;name=maven-1838d132;downloadfilename=maven-1838d132-forge-parent-4.pom \
           https://repo1.maven.org/maven2/org/sonatype/forge/forge-parent/5/forge-parent-5.pom;name=maven-e56188aa;downloadfilename=maven-e56188aa-forge-parent-5.pom \
           https://repo1.maven.org/maven2/org/sonatype/forge/forge-parent/6/forge-parent-6.pom;name=maven-9c5f7cd5;downloadfilename=maven-9c5f7cd5-forge-parent-6.pom \
           https://repo1.maven.org/maven2/org/sonatype/oss/oss-parent/7/oss-parent-7.pom;name=maven-b51f8867;downloadfilename=maven-b51f8867-oss-parent-7.pom \
           https://repo1.maven.org/maven2/org/sonatype/oss/oss-parent/9/oss-parent-9.pom;name=maven-fb40265f;downloadfilename=maven-fb40265f-oss-parent-9.pom \
           https://repo1.maven.org/maven2/org/sonatype/plexus/plexus-build-api/0.0.7/plexus-build-api-0.0.7.jar;name=maven-93417164;downloadfilename=maven-93417164-plexus-build-api-0.0.7.jar \
           https://repo1.maven.org/maven2/org/sonatype/plexus/plexus-build-api/0.0.7/plexus-build-api-0.0.7.pom;name=maven-e067317a;downloadfilename=maven-e067317a-plexus-build-api-0.0.7.pom \
           https://repo1.maven.org/maven2/org/sonatype/plexus/plexus-cipher/1.4/plexus-cipher-1.4.jar;name=maven-5a15fdba;downloadfilename=maven-5a15fdba-plexus-cipher-1.4.jar \
           https://repo1.maven.org/maven2/org/sonatype/plexus/plexus-cipher/1.4/plexus-cipher-1.4.pom;name=maven-a63a2e23;downloadfilename=maven-a63a2e23-plexus-cipher-1.4.pom \
           https://repo1.maven.org/maven2/org/sonatype/plexus/plexus-sec-dispatcher/1.3/plexus-sec-dispatcher-1.3.jar;name=maven-3b0559bb;downloadfilename=maven-3b0559bb-plexus-sec-dispatcher-1.3.jar \
           https://repo1.maven.org/maven2/org/sonatype/plexus/plexus-sec-dispatcher/1.3/plexus-sec-dispatcher-1.3.pom;name=maven-d5e650c5;downloadfilename=maven-d5e650c5-plexus-sec-dispatcher-1.3.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/inject/guice-bean/1.4.2/guice-bean-1.4.2.pom;name=maven-d2ee7efb;downloadfilename=maven-d2ee7efb-guice-bean-1.4.2.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/inject/guice-parent/3.1.0/guice-parent-3.1.0.pom;name=maven-6c1be769;downloadfilename=maven-6c1be769-guice-parent-3.1.0.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/inject/guice-parent/3.2.3/guice-parent-3.2.3.pom;name=maven-5aa8d98b;downloadfilename=maven-5aa8d98b-guice-parent-3.2.3.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/inject/guice-plexus/1.4.2/guice-plexus-1.4.2.pom;name=maven-13a66ca6;downloadfilename=maven-13a66ca6-guice-plexus-1.4.2.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-guice/2.1.7/sisu-guice-2.1.7-noaop.jar;name=maven-240113a2;downloadfilename=maven-240113a2-sisu-guice-2.1.7-noaop.jar \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-guice/2.1.7/sisu-guice-2.1.7.pom;name=maven-2b3f02f2;downloadfilename=maven-2b3f02f2-sisu-guice-2.1.7.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-guice/3.1.0/sisu-guice-3.1.0-no_aop.jar;name=maven-4b76079f;downloadfilename=maven-4b76079f-sisu-guice-3.1.0-no_aop.jar \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-guice/3.1.0/sisu-guice-3.1.0.pom;name=maven-28a7c38b;downloadfilename=maven-28a7c38b-sisu-guice-3.1.0.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-guice/3.2.3/sisu-guice-3.2.3-no_aop.jar;name=maven-004af701;downloadfilename=maven-004af701-sisu-guice-3.2.3-no_aop.jar \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-guice/3.2.3/sisu-guice-3.2.3.pom;name=maven-4a14ec03;downloadfilename=maven-4a14ec03-sisu-guice-3.2.3.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-inject-bean/1.4.2/sisu-inject-bean-1.4.2.jar;name=maven-fb3160e1;downloadfilename=maven-fb3160e1-sisu-inject-bean-1.4.2.jar \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-inject-bean/1.4.2/sisu-inject-bean-1.4.2.pom;name=maven-06d75dd6;downloadfilename=maven-06d75dd6-sisu-inject-bean-1.4.2.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-inject-plexus/1.4.2/sisu-inject-plexus-1.4.2.jar;name=maven-a65e27ae;downloadfilename=maven-a65e27ae-sisu-inject-plexus-1.4.2.jar \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-inject-plexus/1.4.2/sisu-inject-plexus-1.4.2.pom;name=maven-e302200c;downloadfilename=maven-e302200c-sisu-inject-plexus-1.4.2.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-inject/1.4.2/sisu-inject-1.4.2.pom;name=maven-a5991ead;downloadfilename=maven-a5991ead-sisu-inject-1.4.2.pom \
           https://repo1.maven.org/maven2/org/sonatype/sisu/sisu-parent/1.4.2/sisu-parent-1.4.2.pom;name=maven-abb04084;downloadfilename=maven-abb04084-sisu-parent-1.4.2.pom \
           https://repo1.maven.org/maven2/org/sonatype/spice/model-builder/1.3/model-builder-1.3.jar;name=maven-02161ae4;downloadfilename=maven-02161ae4-model-builder-1.3.jar \
           https://repo1.maven.org/maven2/org/sonatype/spice/model-builder/1.3/model-builder-1.3.pom;name=maven-0d2cc363;downloadfilename=maven-0d2cc363-model-builder-1.3.pom \
           https://repo1.maven.org/maven2/org/sonatype/spice/spice-parent/10/spice-parent-10.pom;name=maven-683c012c;downloadfilename=maven-683c012c-spice-parent-10.pom \
           https://repo1.maven.org/maven2/org/sonatype/spice/spice-parent/12/spice-parent-12.pom;name=maven-21a19b26;downloadfilename=maven-21a19b26-spice-parent-12.pom \
           https://repo1.maven.org/maven2/org/sonatype/spice/spice-parent/15/spice-parent-15.pom;name=maven-13d15ddf;downloadfilename=maven-13d15ddf-spice-parent-15.pom \
           https://repo1.maven.org/maven2/org/sonatype/spice/spice-parent/16/spice-parent-16.pom;name=maven-258f43b5;downloadfilename=maven-258f43b5-spice-parent-16.pom \
           https://repo1.maven.org/maven2/org/sonatype/spice/spice-parent/17/spice-parent-17.pom;name=maven-9151f9a5;downloadfilename=maven-9151f9a5-spice-parent-17.pom \
           https://repo1.maven.org/maven2/org/springframework/spring-core/4.3.19.RELEASE/spring-core-4.3.19.RELEASE.jar;name=maven-0c2e0f3d;downloadfilename=maven-0c2e0f3d-spring-core-4.3.19.RELEASE.jar \
           https://repo1.maven.org/maven2/org/springframework/spring-core/4.3.19.RELEASE/spring-core-4.3.19.RELEASE.pom;name=maven-a4ca37ed;downloadfilename=maven-a4ca37ed-spring-core-4.3.19.RELEASE.pom \
           https://repo1.maven.org/maven2/org/tukaani/xz/1.8/xz-1.8.jar;name=maven-8c7964b3;downloadfilename=maven-8c7964b3-xz-1.8.jar \
           https://repo1.maven.org/maven2/org/tukaani/xz/1.8/xz-1.8.pom;name=maven-f29e75cb;downloadfilename=maven-f29e75cb-xz-1.8.pom \
           https://repo1.maven.org/maven2/org/tukaani/xz/1.9/xz-1.9.jar;name=maven-211b306c;downloadfilename=maven-211b306c-xz-1.9.jar \
           https://repo1.maven.org/maven2/org/tukaani/xz/1.9/xz-1.9.pom;name=maven-093be1b0;downloadfilename=maven-093be1b0-xz-1.9.pom \
           https://repo1.maven.org/maven2/org/vafer/jdependency/2.3.0/jdependency-2.3.0.jar;name=maven-a8d7dad7;downloadfilename=maven-a8d7dad7-jdependency-2.3.0.jar \
           https://repo1.maven.org/maven2/org/vafer/jdependency/2.3.0/jdependency-2.3.0.pom;name=maven-177919b1;downloadfilename=maven-177919b1-jdependency-2.3.0.pom \
           https://repo1.maven.org/maven2/org/yaml/snakeyaml/2.0/snakeyaml-2.0.pom;name=maven-43c761f9;downloadfilename=maven-43c761f9-snakeyaml-2.0.pom \
           https://repo1.maven.org/maven2/org/yaml/snakeyaml/2.2/snakeyaml-2.2.jar;name=maven-14679314;downloadfilename=maven-14679314-snakeyaml-2.2.jar \
           https://repo1.maven.org/maven2/org/yaml/snakeyaml/2.2/snakeyaml-2.2.pom;name=maven-e982eadc;downloadfilename=maven-e982eadc-snakeyaml-2.2.pom \
           https://repo1.maven.org/maven2/org/zeroturnaround/zt-exec/1.12/zt-exec-1.12.jar;name=maven-f513af39;downloadfilename=maven-f513af39-zt-exec-1.12.jar \
           https://repo1.maven.org/maven2/org/zeroturnaround/zt-exec/1.12/zt-exec-1.12.pom;name=maven-698c4600;downloadfilename=maven-698c4600-zt-exec-1.12.pom \
           https://repo1.maven.org/maven2/org/zeroturnaround/zt-process-killer/1.11/zt-process-killer-1.11.jar;name=maven-2a1d25c2;downloadfilename=maven-2a1d25c2-zt-process-killer-1.11.jar \
           https://repo1.maven.org/maven2/org/zeroturnaround/zt-process-killer/1.11/zt-process-killer-1.11.pom;name=maven-e7f7fb27;downloadfilename=maven-e7f7fb27-zt-process-killer-1.11.pom \
           https://repo1.maven.org/maven2/oro/oro/2.0.8/oro-2.0.8.jar;name=maven-e00ccdad;downloadfilename=maven-e00ccdad-oro-2.0.8.jar \
           https://repo1.maven.org/maven2/oro/oro/2.0.8/oro-2.0.8.pom;name=maven-9aa9dfeb;downloadfilename=maven-9aa9dfeb-oro-2.0.8.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/annotations/2.46.7/annotations-2.46.7.jar;name=maven-0e66de12;downloadfilename=maven-0e66de12-annotations-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/annotations/2.46.7/annotations-2.46.7.pom;name=maven-17249ada;downloadfilename=maven-17249ada-annotations-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/apache-client/2.46.7/apache-client-2.46.7.jar;name=maven-1b05b91e;downloadfilename=maven-1b05b91e-apache-client-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/apache-client/2.46.7/apache-client-2.46.7.pom;name=maven-a5db5c4d;downloadfilename=maven-a5db5c4d-apache-client-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/apache5-client/2.46.7/apache5-client-2.46.7.jar;name=maven-fc2686aa;downloadfilename=maven-fc2686aa-apache5-client-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/apache5-client/2.46.7/apache5-client-2.46.7.pom;name=maven-51462397;downloadfilename=maven-51462397-apache5-client-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/arns/2.46.7/arns-2.46.7.jar;name=maven-43bcdc92;downloadfilename=maven-43bcdc92-arns-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/arns/2.46.7/arns-2.46.7.pom;name=maven-e95aa921;downloadfilename=maven-e95aa921-arns-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/auth/2.46.7/auth-2.46.7.jar;name=maven-d243b7d3;downloadfilename=maven-d243b7d3-auth-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/auth/2.46.7/auth-2.46.7.pom;name=maven-0fdbe997;downloadfilename=maven-0fdbe997-auth-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-core/2.46.7/aws-core-2.46.7.jar;name=maven-3a11acee;downloadfilename=maven-3a11acee-aws-core-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-core/2.46.7/aws-core-2.46.7.pom;name=maven-be519deb;downloadfilename=maven-be519deb-aws-core-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-json-protocol/2.46.7/aws-json-protocol-2.46.7.jar;name=maven-0506e736;downloadfilename=maven-0506e736-aws-json-protocol-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-json-protocol/2.46.7/aws-json-protocol-2.46.7.pom;name=maven-c4628068;downloadfilename=maven-c4628068-aws-json-protocol-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-query-protocol/2.46.7/aws-query-protocol-2.46.7.jar;name=maven-13bea147;downloadfilename=maven-13bea147-aws-query-protocol-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-query-protocol/2.46.7/aws-query-protocol-2.46.7.pom;name=maven-c4f9b188;downloadfilename=maven-c4f9b188-aws-query-protocol-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-sdk-java-pom/2.46.7/aws-sdk-java-pom-2.46.7.pom;name=maven-7748d92c;downloadfilename=maven-7748d92c-aws-sdk-java-pom-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-xml-protocol/2.46.7/aws-xml-protocol-2.46.7.jar;name=maven-17c45c62;downloadfilename=maven-17c45c62-aws-xml-protocol-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/aws-xml-protocol/2.46.7/aws-xml-protocol-2.46.7.pom;name=maven-81cb2184;downloadfilename=maven-81cb2184-aws-xml-protocol-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/bom-internal/2.46.7/bom-internal-2.46.7.pom;name=maven-b952507e;downloadfilename=maven-b952507e-bom-internal-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/bom/2.46.7/bom-2.46.7.pom;name=maven-bc7580fb;downloadfilename=maven-bc7580fb-bom-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/checksums-spi/2.46.7/checksums-spi-2.46.7.jar;name=maven-d3b0e2f0;downloadfilename=maven-d3b0e2f0-checksums-spi-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/checksums-spi/2.46.7/checksums-spi-2.46.7.pom;name=maven-ac27e38f;downloadfilename=maven-ac27e38f-checksums-spi-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/checksums/2.46.7/checksums-2.46.7.jar;name=maven-6ff01216;downloadfilename=maven-6ff01216-checksums-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/checksums/2.46.7/checksums-2.46.7.pom;name=maven-0d031031;downloadfilename=maven-0d031031-checksums-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/core/2.46.7/core-2.46.7.pom;name=maven-9210df26;downloadfilename=maven-9210df26-core-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/crt-core/2.46.7/crt-core-2.46.7.jar;name=maven-f30033d6;downloadfilename=maven-f30033d6-crt-core-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/crt-core/2.46.7/crt-core-2.46.7.pom;name=maven-2578fd1d;downloadfilename=maven-2578fd1d-crt-core-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/crt/aws-crt/0.45.0/aws-crt-0.45.0-fips-where-available.jar;name=maven-ff2f0787;downloadfilename=maven-ff2f0787-aws-crt-0.45.0-fips-where-available.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/crt/aws-crt/0.45.0/aws-crt-0.45.0.pom;name=maven-9c6ebfcc;downloadfilename=maven-9c6ebfcc-aws-crt-0.45.0.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/ecr/2.46.7/ecr-2.46.7.jar;name=maven-4f3fcdf9;downloadfilename=maven-4f3fcdf9-ecr-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/ecr/2.46.7/ecr-2.46.7.pom;name=maven-5cbf1d1d;downloadfilename=maven-5cbf1d1d-ecr-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/endpoints-spi/2.46.7/endpoints-spi-2.46.7.jar;name=maven-0a182c0c;downloadfilename=maven-0a182c0c-endpoints-spi-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/endpoints-spi/2.46.7/endpoints-spi-2.46.7.pom;name=maven-20358583;downloadfilename=maven-20358583-endpoints-spi-2.46.7.pom \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/software/amazon/awssdk/greengrassv2-data/2.27.x-SNAPSHOT/greengrassv2-data-2.27.x-20240819.211555-1.jar;name=maven-0f5f3317;downloadfilename=maven-0f5f3317-greengrassv2-data-2.27.x-20240819.211555-1.jar \
           https://d2jrmugq4soldf.cloudfront.net/snapshots/software/amazon/awssdk/greengrassv2-data/2.27.x-SNAPSHOT/greengrassv2-data-2.27.x-20240819.211555-1.pom;name=maven-ec0e388a;downloadfilename=maven-ec0e388a-greengrassv2-data-2.27.x-20240819.211555-1.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/greengrassv2/2.46.7/greengrassv2-2.46.7.jar;name=maven-9dab766a;downloadfilename=maven-9dab766a-greengrassv2-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/greengrassv2/2.46.7/greengrassv2-2.46.7.pom;name=maven-08a2e125;downloadfilename=maven-08a2e125-greengrassv2-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth-aws-eventstream/2.46.7/http-auth-aws-eventstream-2.46.7.jar;name=maven-d4435143;downloadfilename=maven-d4435143-http-auth-aws-eventstream-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth-aws-eventstream/2.46.7/http-auth-aws-eventstream-2.46.7.pom;name=maven-590ba2d7;downloadfilename=maven-590ba2d7-http-auth-aws-eventstream-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth-aws/2.46.7/http-auth-aws-2.46.7.jar;name=maven-7db13526;downloadfilename=maven-7db13526-http-auth-aws-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth-aws/2.46.7/http-auth-aws-2.46.7.pom;name=maven-b14948ea;downloadfilename=maven-b14948ea-http-auth-aws-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth-spi/2.46.7/http-auth-spi-2.46.7.jar;name=maven-db8ce223;downloadfilename=maven-db8ce223-http-auth-spi-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth-spi/2.46.7/http-auth-spi-2.46.7.pom;name=maven-bb5274af;downloadfilename=maven-bb5274af-http-auth-spi-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth/2.46.7/http-auth-2.46.7.jar;name=maven-cfb65870;downloadfilename=maven-cfb65870-http-auth-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-auth/2.46.7/http-auth-2.46.7.pom;name=maven-cbe1b368;downloadfilename=maven-cbe1b368-http-auth-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-client-spi/2.46.7/http-client-spi-2.46.7.jar;name=maven-6ac595a0;downloadfilename=maven-6ac595a0-http-client-spi-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-client-spi/2.46.7/http-client-spi-2.46.7.pom;name=maven-165974de;downloadfilename=maven-165974de-http-client-spi-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/http-clients/2.46.7/http-clients-2.46.7.pom;name=maven-aacbe754;downloadfilename=maven-aacbe754-http-clients-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/iam/2.46.7/iam-2.46.7.jar;name=maven-cb4d1fd2;downloadfilename=maven-cb4d1fd2-iam-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/iam/2.46.7/iam-2.46.7.pom;name=maven-0b2fbe4c;downloadfilename=maven-0b2fbe4c-iam-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/identity-spi/2.46.7/identity-spi-2.46.7.jar;name=maven-04037b0a;downloadfilename=maven-04037b0a-identity-spi-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/identity-spi/2.46.7/identity-spi-2.46.7.pom;name=maven-12675ad4;downloadfilename=maven-12675ad4-identity-spi-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/iot/2.46.7/iot-2.46.7.jar;name=maven-b3369eee;downloadfilename=maven-b3369eee-iot-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/iot/2.46.7/iot-2.46.7.pom;name=maven-90b8e296;downloadfilename=maven-90b8e296-iot-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/iotdevicesdk/aws-iot-device-sdk/1.31.0/aws-iot-device-sdk-1.31.0.jar;name=maven-f41dbd12;downloadfilename=maven-f41dbd12-aws-iot-device-sdk-1.31.0.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/iotdevicesdk/aws-iot-device-sdk/1.31.0/aws-iot-device-sdk-1.31.0.pom;name=maven-dec7112a;downloadfilename=maven-dec7112a-aws-iot-device-sdk-1.31.0.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/json-utils/2.46.7/json-utils-2.46.7.jar;name=maven-87cc4f9e;downloadfilename=maven-87cc4f9e-json-utils-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/json-utils/2.46.7/json-utils-2.46.7.pom;name=maven-1a488b14;downloadfilename=maven-1a488b14-json-utils-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/metrics-spi/2.46.7/metrics-spi-2.46.7.jar;name=maven-11cb8851;downloadfilename=maven-11cb8851-metrics-spi-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/metrics-spi/2.46.7/metrics-spi-2.46.7.pom;name=maven-da7d8d9f;downloadfilename=maven-da7d8d9f-metrics-spi-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/profiles/2.46.7/profiles-2.46.7.jar;name=maven-7fc1e03b;downloadfilename=maven-7fc1e03b-profiles-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/profiles/2.46.7/profiles-2.46.7.pom;name=maven-0f0147a6;downloadfilename=maven-0f0147a6-profiles-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/protocol-core/2.46.7/protocol-core-2.46.7.jar;name=maven-b83955e7;downloadfilename=maven-b83955e7-protocol-core-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/protocol-core/2.46.7/protocol-core-2.46.7.pom;name=maven-8a90b543;downloadfilename=maven-8a90b543-protocol-core-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/protocols/2.46.7/protocols-2.46.7.pom;name=maven-b1bea133;downloadfilename=maven-b1bea133-protocols-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/regions/2.46.7/regions-2.46.7.jar;name=maven-b5d24f9c;downloadfilename=maven-b5d24f9c-regions-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/regions/2.46.7/regions-2.46.7.pom;name=maven-c88d4243;downloadfilename=maven-c88d4243-regions-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/retries-spi/2.46.7/retries-spi-2.46.7.jar;name=maven-3b4d05cc;downloadfilename=maven-3b4d05cc-retries-spi-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/retries-spi/2.46.7/retries-spi-2.46.7.pom;name=maven-4973044a;downloadfilename=maven-4973044a-retries-spi-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/retries/2.46.7/retries-2.46.7.jar;name=maven-40bd2c5d;downloadfilename=maven-40bd2c5d-retries-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/retries/2.46.7/retries-2.46.7.pom;name=maven-c6e57d7a;downloadfilename=maven-c6e57d7a-retries-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/s3/2.46.7/s3-2.46.7.jar;name=maven-8621845c;downloadfilename=maven-8621845c-s3-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/s3/2.46.7/s3-2.46.7.pom;name=maven-61233d59;downloadfilename=maven-61233d59-s3-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/sdk-core/2.46.7/sdk-core-2.46.7.jar;name=maven-9ce1df0c;downloadfilename=maven-9ce1df0c-sdk-core-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/sdk-core/2.46.7/sdk-core-2.46.7.pom;name=maven-0e30a8e5;downloadfilename=maven-0e30a8e5-sdk-core-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/services/2.46.7/services-2.46.7.pom;name=maven-02d8f167;downloadfilename=maven-02d8f167-services-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/sts/2.46.7/sts-2.46.7.jar;name=maven-04add8e3;downloadfilename=maven-04add8e3-sts-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/sts/2.46.7/sts-2.46.7.pom;name=maven-ba45d216;downloadfilename=maven-ba45d216-sts-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/third-party-jackson-core/2.46.7/third-party-jackson-core-2.46.7.jar;name=maven-d53b00be;downloadfilename=maven-d53b00be-third-party-jackson-core-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/third-party-jackson-core/2.46.7/third-party-jackson-core-2.46.7.pom;name=maven-18cfda9f;downloadfilename=maven-18cfda9f-third-party-jackson-core-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/third-party/2.46.7/third-party-2.46.7.pom;name=maven-8393178a;downloadfilename=maven-8393178a-third-party-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/utils-lite/2.46.7/utils-lite-2.46.7.jar;name=maven-b7b3ebb6;downloadfilename=maven-b7b3ebb6-utils-lite-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/utils-lite/2.46.7/utils-lite-2.46.7.pom;name=maven-ca584bc7;downloadfilename=maven-ca584bc7-utils-lite-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/awssdk/utils/2.46.7/utils-2.46.7.jar;name=maven-b6403e4e;downloadfilename=maven-b6403e4e-utils-2.46.7.jar \
           https://repo1.maven.org/maven2/software/amazon/awssdk/utils/2.46.7/utils-2.46.7.pom;name=maven-bb59e1fc;downloadfilename=maven-bb59e1fc-utils-2.46.7.pom \
           https://repo1.maven.org/maven2/software/amazon/eventstream/eventstream/1.0.1/eventstream-1.0.1.jar;name=maven-0c37d8e6;downloadfilename=maven-0c37d8e6-eventstream-1.0.1.jar \
           https://repo1.maven.org/maven2/software/amazon/eventstream/eventstream/1.0.1/eventstream-1.0.1.pom;name=maven-f9460cb7;downloadfilename=maven-f9460cb7-eventstream-1.0.1.pom \
           https://repo1.maven.org/maven2/software/amazon/ion/ion-java/1.0.2/ion-java-1.0.2.jar;name=maven-0d127b20;downloadfilename=maven-0d127b20-ion-java-1.0.2.jar \
           https://repo1.maven.org/maven2/software/amazon/ion/ion-java/1.0.2/ion-java-1.0.2.pom;name=maven-20a643c4;downloadfilename=maven-20a643c4-ion-java-1.0.2.pom \
           https://repo1.maven.org/maven2/sslext/sslext/1.2-0/sslext-1.2-0.jar;name=maven-4ec193f8;downloadfilename=maven-4ec193f8-sslext-1.2-0.jar \
           https://repo1.maven.org/maven2/sslext/sslext/1.2-0/sslext-1.2-0.pom;name=maven-75929e16;downloadfilename=maven-75929e16-sslext-1.2-0.pom \
           https://repo1.maven.org/maven2/stax/stax-api/1.0.1/stax-api-1.0.1.jar;name=maven-d1968436;downloadfilename=maven-d1968436-stax-api-1.0.1.jar \
           https://repo1.maven.org/maven2/stax/stax-api/1.0.1/stax-api-1.0.1.pom;name=maven-87b13ae1;downloadfilename=maven-87b13ae1-stax-api-1.0.1.pom \
           https://repo1.maven.org/maven2/xerces/xercesImpl/2.8.1/xercesImpl-2.8.1.jar;name=maven-f95f3ad1;downloadfilename=maven-f95f3ad1-xercesImpl-2.8.1.jar \
           https://repo1.maven.org/maven2/xerces/xercesImpl/2.8.1/xercesImpl-2.8.1.pom;name=maven-111d67b5;downloadfilename=maven-111d67b5-xercesImpl-2.8.1.pom \
           https://repo1.maven.org/maven2/xerces/xercesImpl/2.9.1/xercesImpl-2.9.1.jar;name=maven-6ae540a7;downloadfilename=maven-6ae540a7-xercesImpl-2.9.1.jar \
           https://repo1.maven.org/maven2/xerces/xercesImpl/2.9.1/xercesImpl-2.9.1.pom;name=maven-24690075;downloadfilename=maven-24690075-xercesImpl-2.9.1.pom \
           https://repo1.maven.org/maven2/xml-apis/xml-apis/1.0.b2/xml-apis-1.0.b2.jar;name=maven-8232f348;downloadfilename=maven-8232f348-xml-apis-1.0.b2.jar \
           https://repo1.maven.org/maven2/xml-apis/xml-apis/1.0.b2/xml-apis-1.0.b2.pom;name=maven-7bc38e7a;downloadfilename=maven-7bc38e7a-xml-apis-1.0.b2.pom \
           https://repo1.maven.org/maven2/xml-apis/xml-apis/1.3.03/xml-apis-1.3.03.pom;name=maven-c60d2177;downloadfilename=maven-c60d2177-xml-apis-1.3.03.pom \
           https://repo1.maven.org/maven2/xml-apis/xml-apis/1.3.04/xml-apis-1.3.04.jar;name=maven-d404aa88;downloadfilename=maven-d404aa88-xml-apis-1.3.04.jar \
           https://repo1.maven.org/maven2/xml-apis/xml-apis/1.3.04/xml-apis-1.3.04.pom;name=maven-35a1fd49;downloadfilename=maven-35a1fd49-xml-apis-1.3.04.pom \
           https://repo1.maven.org/maven2/xml-apis/xml-apis/2.0.2/xml-apis-2.0.2.pom;name=maven-a902d962;downloadfilename=maven-a902d962-xml-apis-2.0.2.pom \
           https://repo1.maven.org/maven2/xmlunit/xmlunit/1.5/xmlunit-1.5.jar;name=maven-b0413999;downloadfilename=maven-b0413999-xmlunit-1.5.jar \
           https://repo1.maven.org/maven2/xmlunit/xmlunit/1.5/xmlunit-1.5.pom;name=maven-092e64f9;downloadfilename=maven-092e64f9-xmlunit-1.5.pom \
           "

# Commit of tag v${PV} (bitbake checks that the tag points to it)
SRCREV_greengrass = "48ddc8e0ae0c3226c23e66b4eb86a79d8707182c"

UPSTREAM_CHECK_REGEX ?= "releases/tag/v?(?P<pver>\d+(\.\d+)+)"

UPSTREAM_CHECK_URI = "https://github.com/aws-greengrass/aws-greengrass-nucleus/tags"

GG_USESYSTEMD = "${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'yes', 'no', d)}"

inherit systemd useradd ptest pkgconfig maven_update_deps

COMPATIBLE_MACHINE:armv7a = "(.*)"
COMPATIBLE_MACHINE:armv7ve = "(.*)"
COMPATIBLE_MACHINE:x86 = "(.*)"
COMPATIBLE_MACHINE:x86-64 = "(.*)"
COMPATIBLE_MACHINE:aarch64 = "(.*)"
COMPATIBLE_MACHINE:riscv64 = "null"

FILES:${PN} += "\
    /${GG_BASENAME} \
    ${systemd_unitdir} \
    "

RDEPENDS:${PN} += "\
    ca-certificates \
    java-11 \
    python3-core \
    python3-json \
    python3-numbers \
    sudo \
    "

# Configure Maven environment
export JAVA_HOME = "${STAGING_LIBDIR_NATIVE}/jvm/jdk-11-native"
export MAVEN_OPTS = "-Xmx2048m -XX:MaxPermSize=512m"

python do_configure() {
    import os
    import shutil
    import re
    
    s_dir = d.getVar("S")
    dl_dir = d.getVar("DL_DIR")
    thisdir = d.getVar("THISDIR")
    bpn = d.getVar("BPN")
    
    # Read the mapping file
    map_file = os.path.join(thisdir, f"{bpn}-maven-map.txt")
    if not os.path.exists(map_file):
        bb.fatal("Maven mapping file not found. Run: bitbake greengrass -c update_maven_deps")
    
    # Create Maven local repository
    maven_repo = os.path.join(s_dir, ".m2", "repository")
    os.makedirs(maven_repo, exist_ok=True)
    
    # Copy artifacts from DL_DIR to Maven repository structure
    snapshot_dirs = set()
    with open(map_file, 'r') as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            
            download_name, repo_path = line.split(' ', 1)
            src_file = os.path.join(dl_dir, download_name)
            dst_file = os.path.join(maven_repo, repo_path)
            
            if not os.path.exists(src_file):
                bb.fatal(f"Downloaded file not found: {src_file}")
            
            os.makedirs(os.path.dirname(dst_file), exist_ok=True)
            shutil.copy2(src_file, dst_file)
            
            # Track SNAPSHOT directories for symlink creation
            if "SNAPSHOT" in repo_path:
                snapshot_dirs.add(os.path.dirname(dst_file))
    
    # Create generic SNAPSHOT files for Maven (copy from timestamped versions)
    for snapshot_dir in snapshot_dirs:
        # Determine the SNAPSHOT version from directory name
        # e.g., /path/to/artifact/2.1.1-SNAPSHOT/ -> 2.1.1-SNAPSHOT
        snapshot_version = os.path.basename(snapshot_dir)
        
        # Get artifact name from parent directory
        # e.g., /path/to/component-common/2.1.1-SNAPSHOT/ -> component-common
        artifact_name = os.path.basename(os.path.dirname(snapshot_dir))
        
        for timestamped_file in os.listdir(snapshot_dir):
            # Match timestamped SNAPSHOT files: artifact-version-timestamp-buildnum.ext
            # e.g., component-common-2.1.1-20240722.172146-16.jar
            match = re.match(r'(.+)-(\d{8}\.\d{6})-(\d+)\.(jar|pom|xml)$', timestamped_file)
            if match:
                _, timestamp, build_num, ext = match.groups()
                generic_name = f"{artifact_name}-{snapshot_version}.{ext}"
                generic_path = os.path.join(snapshot_dir, generic_name)
                timestamped_path = os.path.join(snapshot_dir, timestamped_file)
                
                # Copy timestamped file to generic name
                if not os.path.exists(generic_path):
                    shutil.copy2(timestamped_path, generic_path)
    
    bb.note(f"Set up Maven local repository at {maven_repo}")
}

do_compile() {
    cd ${S}

    bbnote "Building Greengrass Nucleus with Maven..."
    bbnote "JAVA_HOME: ${JAVA_HOME}"

    # Build with Maven in offline mode using pre-downloaded dependencies
    # -B: batch mode (non-interactive)
    # -o: offline mode
    # -Dmaven.repo.local: use local repository
    # -DskipTests: skip running tests
    # -Dmaven.javadoc.skip: skip javadoc generation
    # -Dmaven.source.skip: skip source jar generation
    mvn -B -o clean package \
        -Dmaven.repo.local=${S}/.m2/repository \
        -DskipTests \
        -Dmaven.javadoc.skip=true \
        -Dmaven.source.skip=true \
        -Dcheckstyle.skip=true \
        -Dspotbugs.skip=true \
        -Dlicense.skip=true

    bbnote "Maven build completed successfully"

    # Verify the JAR was built
    if [ ! -f ${S}/target/Greengrass.jar ]; then
        bbfatal "Greengrass.jar was not built! Check Maven output."
    fi
}

do_install() {
    install -d ${GG_ROOT}/config
    install -d ${GG_ROOT}/alts
    install -d ${GG_ROOT}/alts/init
    install -d ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus
    install -d ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus/bin
    install -d ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus/conf
    install -d ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus/lib
    ln -s /${GG_BASENAME}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus ${GG_ROOT}/alts/init/distro

    install -m 0440 ${S}/LICENSE ${GG_ROOT}
    install -m 0640 ${UNPACKDIR}/greengrassv2-init.yaml ${GG_ROOT}/config/config.yaml.clean
    install -m 0640 ${S}/scripts/greengrass.service.template \
        ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus/bin/greengrass.service.template
    install -m 0750 ${S}/scripts/loader \
        ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus/bin/loader
    install -m 0640 ${S}/conf/recipe.yaml \
        ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus/conf/recipe.yaml
    install -m 0740 ${S}/target/Greengrass.jar \
        ${GG_ROOT}/packages/artifacts-unarchived/aws.greengrass.Nucleus/${PV}/aws.greengrass.nucleus/lib/Greengrass.jar

    ln -s /${GG_BASENAME}/alts/init ${GG_ROOT}/alts/current

    # Install systemd service file
    install -d ${D}${systemd_unitdir}/system/
    install -m 0644 ${S}/scripts/greengrass.service.template ${D}${systemd_unitdir}/system/greengrass.service
    sed -i -e "s,REPLACE_WITH_GG_LOADER_FILE,/${GG_BASENAME}/alts/current/distro/bin/loader,g" ${D}${systemd_unitdir}/system/greengrass.service
    sed -i -e "s,REPLACE_WITH_GG_LOADER_PID_FILE,/var/run/greengrass.pid,g" ${D}${systemd_unitdir}/system/greengrass.service

    # Install base Greengrass config
    AWS_DEFAULT_REGION=${GGV2_REGION} \
    PROXY_USER=ggc_user:ggc_group \
    envsubst < ${UNPACKDIR}/config.yaml.template > ${GG_ROOT}/config/config.yaml

}

SYSTEMD_AUTO_ENABLE = "enable"
SYSTEMD_SERVICE:${PN} = "greengrass.service"

USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "-r ggc_group"
USERADD_PARAM:${PN} = "-r -M -N -g ggc_group -s /bin/false ggc_user"
GROUP_MEMS_PARAM:${PN} = ""

#
# Disable failing QA checks:
#
#   Binary was already stripped
#   No GNU_HASH in the elf binary
#
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} += "already-stripped ldflags file-rdeps"

do_merge_config() {
    # Merge configuration fragments from installed components
    python3 -c "
import os
import yaml
import glob

def deep_merge(base_dict, update_dict):
    '''Recursively merge two dictionaries, with special handling for arrays'''
    for key, value in update_dict.items():
        if key in base_dict:
            if isinstance(base_dict[key], dict) and isinstance(value, dict):
                # Recursively merge dictionaries
                deep_merge(base_dict[key], value)
            elif isinstance(base_dict[key], list) and isinstance(value, list):
                # Merge arrays, avoiding duplicates
                for item in value:
                    if item not in base_dict[key]:
                        base_dict[key].append(item)
            else:
                # Overwrite with new value
                base_dict[key] = value
        else:
            base_dict[key] = value
    return base_dict

def load_yaml_file(file_path):
    '''Load YAML file, handling both single and multiple documents'''
    with open(file_path, 'r') as f:
        content = f.read()

    # Check if file has multiple documents (contains ---)
    if '---' in content and content.count('---') > 1:
        # Multiple documents - load all and merge them
        docs = list(yaml.safe_load_all(content))
        merged = {}
        for doc in docs:
            if doc:  # Skip empty documents
                merged = deep_merge(merged, doc)
        return merged
    else:
        # Single document
        return yaml.safe_load(content)

# Get recipes that have fragments (from dependency list)
fragment_recipes = '${GREENGRASS_FRAGMENT_RECIPES}'.split()

print(f'Greengrass components/plugins with fragments: {fragment_recipes}')

# Find fragments only from recipes with fragments
fragments_to_merge = []

print('Searching for Greengrass config fragments from components/plugins...')

# Look for fragments in recipe work directories
work_dir = '${TMPDIR}/work'
for recipe in fragment_recipes:
    # Search for this recipe's work directory and fragments
    recipe_pattern = os.path.join(work_dir, '*', recipe, '*', f'deploy-{recipe}', 'greengrass-plugin-fragments')
    matching_dirs = glob.glob(recipe_pattern)

    for fragment_dir in matching_dirs:
        if os.path.exists(fragment_dir):
            print(f'Found fragment directory: {fragment_dir}')
            # Find all .yaml files in this recipe's fragment directory
            for fragment_file in os.listdir(fragment_dir):
                if fragment_file.endswith('.yaml'):
                    fragment_path = os.path.join(fragment_dir, fragment_file)
                    print(f'Found config fragment: {recipe} -> {fragment_path}')
                    fragments_to_merge.append(fragment_path)

if fragments_to_merge:
    print(f'Merging {len(fragments_to_merge)} Greengrass configuration fragments')

    base_config_path = '${GG_ROOT}/config/config.yaml'

    try:
        # Load base configuration
        merged_config = load_yaml_file(base_config_path)

        # Merge each fragment
        for fragment_path in fragments_to_merge:
            fragment_config = load_yaml_file(fragment_path)
            if fragment_config:
                merged_config = deep_merge(merged_config, fragment_config)
                print(f'Merged fragment: {os.path.basename(fragment_path)}')

        # Write merged configuration back
        with open(base_config_path, 'w') as f:
            yaml.dump(merged_config, f, default_flow_style=False, sort_keys=False)

        print('Configuration merge completed successfully')

        # Show what components were merged for verification
        if 'services' in merged_config:
            components = [key for key in merged_config.get('services', {}).keys() if key.startswith('com.')]
            if components:
                print('Components in merged configuration: ' + ', '.join(components))

    except Exception as e:
        print(f'Error during configuration merge: {e}')
        raise
else:
    print('No Greengrass configuration fragments found from installed components')
"
}

addtask merge_config after do_install before do_package

# Ensure merge_config runs after all component deploy tasks (exclude ptest packages to avoid circular deps)
do_merge_config[depends] += "${@' '.join([f'{recipe}:do_deploy' for recipe in (d.getVar('IMAGE_INSTALL') or '').split() + (d.getVar('RDEPENDS:' + d.getVar('PN')) or '').split() if (recipe.startswith('greengrass-component-') or recipe.startswith('greengrass-plugin-')) and not recipe.endswith('-ptest')])}"

# Store list of components/plugins with fragments for merge script
GREENGRASS_FRAGMENT_RECIPES = "${@' '.join([recipe for recipe in (d.getVar('IMAGE_INSTALL') or '').split() + (d.getVar('RDEPENDS:' + d.getVar('PN')) or '').split() if (recipe.startswith('greengrass-component-') or recipe.startswith('greengrass-plugin-')) and not recipe.endswith('-ptest')])}"

# Ensure images rebuild when configuration changes
do_merge_config[vardepsexclude] += "BB_TASKHASH"
