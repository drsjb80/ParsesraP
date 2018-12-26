import sys
from socket import *
from threading import Thread
import time

class PipeThread(Thread):
    def __init__(self, source, sink):
        Thread.__init__(self)
        self.source = source
        self.sink = sink

    def run(self):
        while 1:
            try:
                data = self.source.recv(4096)
                if not data:
                    break
                self.sink.sendall(data)
            except:
                break

        self.source.close()
        self.sink.close()

class Pinhole(Thread):
    def __init__(self, source_IP, source_port, sink_IP, sink_port):
        Thread.__init__(self)

        self.sink_IP = sink_IP
        self.sink_port = sink_port

        self.sourcesock = socket(AF_INET, SOCK_STREAM)
        self.sourcesock.bind((source_IP, source_port))
        self.sourcesock.listen(5)

    def run(self):
        while 1:
            source, address = self.sourcesock.accept()

            sink = socket(AF_INET, SOCK_STREAM)
            sink.connect((self.sink_IP, self.sink_port))

            PipeThread(source, sink).start()
            PipeThread(sink, source).start()

print('Starting Pinhole')

# from port tohost toport
Pinhole('localhost', 5007, 'localhost', 8000).start()
