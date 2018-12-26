import sys
from socket import *
from threading import Thread
import time

LOGGING = 1

def log(s):
    if LOGGING:
        print('%s:%s' % (time.ctime(), s))
        sys.stdout.flush()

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

        log('%s terminating' % self)

class Pinhole(Thread):
    def __init__(self, sourceIP, sourceport, sinkIP, sinkport):
        Thread.__init__(self)

        self.sinkIP = sinkIP
        self.sinkport = sinkport

        self.sourcesock = socket(AF_INET, SOCK_STREAM)
        self.sourcesock.bind((sourceIP, sourceport))
        self.sourcesock.listen(5)

    def run(self):
        while 1:
            newsock, address = self.sourcesock.accept()
            fwd = socket(AF_INET, SOCK_STREAM)
            fwd.connect((self.sinkIP, self.sinkport))
            PipeThread(newsock, fwd).start()
            PipeThread(fwd, newsock).start()

print('Starting Pinhole')

# from port tohost toport
Pinhole('localhost', 5007, 'localhost', 8000).start()
