cmake_minimum_required(VERSION 3.10.2)

project("ps4emu")

add_library(
        ps4emu
        SHARED
        main.cpp)

find_library(
        log-lib
        log)

target_link_libraries(
        ps4emu
        ${log-lib})
