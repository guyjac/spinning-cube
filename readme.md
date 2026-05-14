
# Running the demo:

## build classpaths

`mvn -q -DincludeScope=runtime -Dmdep.outputFile=cp.txt dependency:build-classpath`

## compling
`mvn clean compile`

## launching
`
java -XstartOnFirstThread -cp "target/classes:$(cat cp.txt)" Main
`