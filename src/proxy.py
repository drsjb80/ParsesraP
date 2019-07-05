from socket import *
from threading import Thread

# started from: http://code.activestate.com/recipes/114642/

class PipeThread(Thread):
    def __init__(self, source, dest, capture, limit=0):
        Thread.__init__(self)
        self.source = source
        self.dest = dest
        self.capture = capture
        self.limit = limit

    def run(self):
        count = 0
        while 1:
            try:
                data = self.source.recv(4096)
                count += len(data)

                if not data:
                    break

                if self.capture:
                    # here's where to save the data
                    print(data)

                self.dest.sendall(data)

                if self.limit > 0 and count > self.limit:
                    break
            except:
                break

        self.source.close()
        self.dest.close()

source_socket = socket(AF_INET, SOCK_STREAM)
source_socket.bind(('localhost', 5007))
source_socket.listen(4)

while True:
    try:
        source, address = source_socket.accept()

        dest = socket(AF_INET, SOCK_STREAM)
        dest.connect(('localhost', 8000))

        # capture the queries,
        t1 = PipeThread(source, dest, True, 4096).start()
        # not the responses.
        t2 = PipeThread(dest, source, False).start()

        # to avoid a DOS attack, put two joins in here and/or keep track of
        # the number of threads here. could create a list and join the
        # first when "full"
    except:
        break

source_socket.close()
