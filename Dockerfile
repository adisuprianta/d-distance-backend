FROM openjdk:17-alpine
ADD D-Distance-Mobile-0.0.1-SNAPSHOT.jar D-Distance-Mobile-0.0.1-SNAPSHOT.jar
CMD ["java", "-jar", "/D-Distance-Mobile-0.0.1-SNAPSHOT.jar"]
