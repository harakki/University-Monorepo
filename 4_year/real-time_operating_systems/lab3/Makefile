export QNX_HOST=/usr/qnx650/host/qnx6/x86
export QNX_TARGET=/usr/qnx650/target/qnx6

CXXFLAGS=-g -O0

all:
	mkdir -p bin
	$(CXX) $(CXXFLAGS) 1.cpp -o bin/1 -lvg -lm
	$(CXX) $(CXXFLAGS) 2.cpp -o bin/2 -lvg -lm
	$(CXX) $(CXXFLAGS) 3.cpp -o bin/3 -lvg -lm
	$(CXX) $(CXXFLAGS) 4-boiler.cpp -o bin/4-boiler -lvg -lm -lsocket
	$(CXX) $(CXXFLAGS) 4-storage.cpp -o bin/4-storage -lvg -lm -lsocket

clean:
	rm -rf bin
