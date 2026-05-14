
# Running the demo:

## build classpaths

`mvn -q -DincludeScope=runtime -Dmdep.outputFile=cp.txt dependency:build-classpath`

## compling
`mvn clean compile`

## launching
`
java -XstartOnFirstThread -cp "target/classes:$(cat cp.txt)" Main
`


<img width="815" height="652" alt="Screenshot 2026-05-13 at 21 36 31" src="https://github.com/user-attachments/assets/888134aa-f6e2-4718-ae3b-ad1e97f1d6c0" />
