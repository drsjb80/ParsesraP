import sys
from socket import *
from threading import Thread
import time

class PipeThread(Thread):
    def __init__(self, source, sink, capture):
        Thread.__init__(self)
        self.source = source
        self.sink = sink
        self.capture = capture

    def run(self):
        while 1:
            try:
                data = self.source.recv(4096)
                if not data:
                    break
                if self.capture:
                    print(data)
                self.sink.sendall(data)
            except:
                break

        self.source.close()
        self.sink.close()

sourcesock = socket(AF_INET, SOCK_STREAM)
sourcesock.bind(('localhost', 5007))
sourcesock.listen(5)

while 1:
    try:
        source, address = sourcesock.accept()

        sink = socket(AF_INET, SOCK_STREAM)
        sink.connect(('localhost', 8000))

        PipeThread(source, sink, True).start()
        PipeThread(sink, source, False).start()
    except:
        break
