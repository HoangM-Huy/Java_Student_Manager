### COMPILE ###

# Compile Server
javac -d bin -sourcepath src `
  src\server\Server.java `
  src\server\ClientHandler.java `
  src\server\StudentManager.java

# Compile Client
javac -d bin -sourcepath src src\client\Main.java

### RUN ###

# Run server
java -cp bin server.Server

# Run client
java -cp bin client.Main