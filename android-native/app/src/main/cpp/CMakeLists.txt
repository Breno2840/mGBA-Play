cmake_minimum_required(VERSION 3.22.1)
project(mgbaplay LANGUAGES C CXX)

add_library(mgbaplay SHARED native-lib.cpp)

find_library(android-log log)
target_link_libraries(mgbaplay PRIVATE ${android-log})

# Integration point for the mGBA core.
# The exact upstream CMake target and Android feature flags must be validated
# before linking; the current smoke test does not claim to emulate games.
