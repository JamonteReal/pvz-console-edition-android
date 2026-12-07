// Clang 20 emits the C23 roundevenf symbol, which Windows UCRT does not export
// and older Android libm does not have either.
#if defined(__x86_64__) || defined(_M_X64)
#include <smmintrin.h>

extern "C" __attribute__((target("sse4.1"))) float roundevenf(float value) {
  const __m128 input = _mm_set_ss(value);
  return _mm_cvtss_f32(_mm_round_ss(input, input,
      _MM_FROUND_TO_NEAREST_INT | _MM_FROUND_NO_EXC));
}
#elif defined(__aarch64__) || defined(_M_ARM64)
// FRINTN rounds to nearest with ties to even, whatever the FPCR mode.
extern "C" float roundevenf(float value) {
  float result;
  __asm__("frintn %s0, %s1" : "=w"(result) : "w"(value));
  return result;
}
#endif
